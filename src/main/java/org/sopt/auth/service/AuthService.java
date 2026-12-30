package org.sopt.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.sopt.auth.config.JwtProperties;
import org.sopt.auth.controller.dto.request.LoginRequest;
import org.sopt.auth.controller.dto.response.TokenResponse;
import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.auth.jwt.JwtProcessor;
import org.sopt.auth.jwt.TokenType;
import org.sopt.auth.oidc.AppleOAuthRevoker;
import org.sopt.auth.oidc.OidcJwtDecoder;
import org.sopt.auth.oidc.OidcJwtDecoder.DecodedOidcUser;
import org.sopt.auth.repository.RefreshTokenRepository;
import org.sopt.auth.repository.TokenBlacklistRepository;
import org.sopt.auth.type.OAuthProvider;
import org.sopt.common.util.TokenHasher;
import org.sopt.party.service.PartyMemberService;
import org.sopt.user.dto.response.TokenClaimsResult;
import org.sopt.user.entity.ReportTargetType;
import org.sopt.user.entity.User;
import org.sopt.user.entity.UserOAuthCredential;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.BlockRepository;
import org.sopt.user.repository.ReportRepository;
import org.sopt.user.repository.UserOAuthCredentialRepository;
import org.sopt.user.repository.UserRepository;
import org.sopt.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
	private final OidcJwtDecoder oidcJwtDecoder;
	private final UserService userService;
	private final UserRepository userRepository;
	private final JwtProcessor jwtProcessor;
	private final JwtProperties jwtProperties;
	private final RefreshTokenRepository refreshTokenRepository;
	private final TokenBlacklistRepository tokenBlacklistRepository;
	private final UserOAuthCredentialRepository userOAuthCredentialRepository;
	private final AppleOAuthRevoker appleOAuthRevoker;
	private final ReportRepository reportRepository;
	private final BlockRepository blockRepository;
	private final PartyMemberService partyMemberService;

	public TokenResponse login(LoginRequest request) {
		DecodedOidcUser oidcUser = oidcJwtDecoder.decodeUser(request.provider(), request.idToken());

		TokenClaimsResult tokenClaims = userService.getOrCreateTokenResult(
			oidcUser.oauthId(),
			request.provider(),
			oidcUser.email(),
			request.authorizationCode(),
			request.termsAgreed()
		);

		return issueTokenPair(tokenClaims.userId(), tokenClaims.userRole());
	}

	public TokenResponse reissue(String refreshToken) {
		Claims refreshClaims = jwtProcessor.validate(refreshToken);
		if (jwtProcessor.extractTokenType(refreshClaims) != TokenType.REFRESH) {
			throw new InvalidTokenException();
		}

		Long userId = jwtProcessor.extractUserId(refreshClaims);
		if (!userService.existsById(userId)) {
			throw new InvalidTokenException();
		}
		String role = jwtProcessor.extractUserRole(refreshClaims).name();

		if (!refreshTokenRepository.deleteIfExists(refreshToken)) {
			throw new InvalidTokenException();
		}
		String newAccessToken = jwtProcessor.issueAccessToken(userId, role);
		String newRefreshToken = jwtProcessor.issueRefreshToken(userId, role);
		refreshTokenRepository.save(newRefreshToken, Duration.ofMillis(jwtProperties.refreshTokenExpiryMs()));
		return new TokenResponse(newAccessToken, newRefreshToken);
	}

	public void logout(String accessToken, String refreshToken) {
		Claims accessClaims = jwtProcessor.validate(accessToken);
		if (jwtProcessor.extractTokenType(accessClaims) != TokenType.ACCESS) {
			throw new InvalidTokenException();
		}
		Claims refreshClaims = jwtProcessor.validate(refreshToken);
		if (jwtProcessor.extractTokenType(refreshClaims) != TokenType.REFRESH
			|| !jwtProcessor.extractUserId(accessClaims).equals(jwtProcessor.extractUserId(refreshClaims))) {
			throw new InvalidTokenException();
		}
		if (!refreshTokenRepository.deleteIfExists(refreshToken)) {
			throw new InvalidTokenException();
		}
		Duration ttl = Duration.between(Instant.now(), jwtProcessor.extractExpiration(accessClaims));
		if (ttl.isPositive()) {
			tokenBlacklistRepository.blacklist(accessToken, ttl);
		}
	}

	@Transactional
	public void withdraw(Long userId, String accessTokenHash, String refreshToken) {
		Claims refreshClaims = jwtProcessor.validate(refreshToken);
		if (jwtProcessor.extractTokenType(refreshClaims) != TokenType.REFRESH
			|| !userId.equals(jwtProcessor.extractUserId(refreshClaims))) {
			throw new InvalidTokenException();
		}
		String refreshTokenHash = TokenHasher.hash(refreshToken);
		if (!refreshTokenRepository.isValidHash(refreshTokenHash)) {
			throw new InvalidTokenException();
		}

		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(UserNotFoundException::new);

		revokeOAuthConnection(userId, user.getOauthProvider());

		reportRepository.deleteByReporterId(userId);
		reportRepository.deleteByTargetTypeAndTargetIds(ReportTargetType.USER, List.of(userId));
		blockRepository.deleteByBlocker_IdOrBlocked_Id(userId, userId);
		partyMemberService.deleteUserDataForWithdraw(userId);
		partyMemberService.leaveAllParties(userId);
		userOAuthCredentialRepository.deleteByUserId(userId);
		user.withdraw(LocalDateTime.now());

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				try {
					refreshTokenRepository.deleteHash(refreshTokenHash);
				} catch (RuntimeException exception) {
					log.warn("Failed to remove withdrawn user's refresh token from Redis", exception);
				}
				try {
					tokenBlacklistRepository.blacklistHash(
						accessTokenHash, Duration.ofMillis(jwtProperties.accessTokenExpiryMs()));
				} catch (RuntimeException exception) {
					log.warn("Failed to blacklist withdrawn user's access token in Redis", exception);
				}
			}
		});
	}

	private TokenResponse issueTokenPair(long userId, String userRole) {
		String accessToken = jwtProcessor.issueAccessToken(userId, userRole);
		String refreshToken = jwtProcessor.issueRefreshToken(userId, userRole);

		refreshTokenRepository.save(refreshToken, Duration.ofMillis(jwtProperties.refreshTokenExpiryMs()));

		return new TokenResponse(accessToken, refreshToken);
	}

	private void revokeOAuthConnection(long userId, OAuthProvider provider) {
		if (provider != OAuthProvider.APPLE) {
			return;
		}
		String refreshToken = userOAuthCredentialRepository.findByUserId(userId)
			.map(UserOAuthCredential::getRefreshToken)
			.orElse(null);

		if(!StringUtils.hasText(refreshToken)) {
			return;
		}
		appleOAuthRevoker.revoke(refreshToken);
	}
}

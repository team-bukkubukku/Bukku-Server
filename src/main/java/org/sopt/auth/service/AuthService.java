package org.sopt.auth.service;

import java.time.Duration;
import java.time.Instant;

import org.sopt.auth.config.JwtProperties;
import org.sopt.auth.controller.dto.request.LoginRequest;
import org.sopt.auth.controller.dto.response.TokenResponse;
import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.auth.jwt.JwtProcessor;
import org.sopt.auth.jwt.TokenType;
import org.sopt.auth.oidc.OidcJwtDecoder;
import org.sopt.auth.oidc.OidcJwtDecoder.DecodedOidcUser;
import org.sopt.auth.repository.RefreshTokenRepository;
import org.sopt.auth.repository.TokenBlacklistRepository;
import org.sopt.user.dto.response.TokenClaimsResult;
import org.sopt.user.service.UserService;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final OidcJwtDecoder oidcJwtDecoder;
	private final UserService userService;
	private final JwtProcessor jwtProcessor;
	private final JwtProperties jwtProperties;
	private final RefreshTokenRepository refreshTokenRepository;
	private final TokenBlacklistRepository tokenBlacklistRepository;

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
		String newAccessToken;
		String newRefreshToken;
		do {
			newAccessToken = jwtProcessor.issueAccessToken(userId, role);
			newRefreshToken = jwtProcessor.issueRefreshToken(userId, role);
			if (newRefreshToken.equals(refreshToken)) {
				try {
					Thread.sleep(50);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("Interrupted while issuing distinct tokens", e);
				}
			}
		} while (newRefreshToken.equals(refreshToken));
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

	private TokenResponse issueTokenPair(long userId, String userRole) {
		String accessToken = jwtProcessor.issueAccessToken(userId, userRole);
		String refreshToken = jwtProcessor.issueRefreshToken(userId, userRole);

		refreshTokenRepository.save(refreshToken, Duration.ofMillis(jwtProperties.refreshTokenExpiryMs()));

		return new TokenResponse(accessToken, refreshToken);
	}
}

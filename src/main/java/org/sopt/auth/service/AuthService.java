package org.sopt.auth.service;

import java.time.Duration;

import org.sopt.auth.config.JwtProperties;
import org.sopt.auth.controller.dto.request.LoginRequest;
import org.sopt.auth.controller.dto.response.TokenResponse;
import org.sopt.auth.jwt.JwtProcessor;
import org.sopt.auth.oidc.OidcJwtDecoder;
import org.sopt.auth.repository.RefreshTokenRepository;
import org.sopt.auth.repository.TokenBlacklistRepository;
import org.sopt.user.dto.response.TokenClaimsResult;
import org.sopt.user.service.UserService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	private static final String TOKEN_PREFIX = "Bearer";

	private final OidcJwtDecoder oidcJwtDecoder;
	private final UserService userService;
	private final JwtProcessor jwtProcessor;
	private final JwtProperties jwtProperties;
	private final TokenBlacklistRepository tokenBlacklistRepository;
	private final RefreshTokenRepository refreshTokenRepository;

	public TokenResponse login(LoginRequest request) {
		String oauthId = oidcJwtDecoder.extractSubject(request.provider(), request.idToken());

		TokenClaimsResult tokenClaims = userService.getTokenResult(
			oauthId,
			request.provider(),
			request.authorizationCode()
		);

		return issueTokenPair(tokenClaims.userId(), tokenClaims.userRole());
	}

	private TokenResponse issueTokenPair(long userId, String userRole) {
		String accessToken = jwtProcessor.issueAccessToken(userId, userRole);
		String refreshToken = jwtProcessor.issueRefreshToken(userId, userRole);

		refreshTokenRepository.save(refreshToken, Duration.ofMillis(jwtProperties.refreshTokenExpiryMs()));

		return new TokenResponse(accessToken, refreshToken);
	}
}

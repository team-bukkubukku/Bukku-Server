package org.sopt.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
	String secret,
	String issuer,
	Long accessTokenExpiryMs,
	Long refreshTokenExpiryMs
) {
}

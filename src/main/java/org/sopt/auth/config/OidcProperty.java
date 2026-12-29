package org.sopt.auth.config;

public record OidcProperty(
	String jwkSetUri,
	String issuer,
	String clientId
) {
}

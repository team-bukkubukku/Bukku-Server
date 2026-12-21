package org.sopt.auth.controller.dto.request;

import org.sopt.auth.type.OAuthProvider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(
	@NotNull OAuthProvider provider,
	@NotBlank String idToken,
	String authorizationCode,
	Boolean termsAgreed
) {
}

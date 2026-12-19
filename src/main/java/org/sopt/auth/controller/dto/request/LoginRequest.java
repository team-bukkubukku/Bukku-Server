package org.sopt.auth.controller.dto.request;

import org.sopt.auth.type.OAuthProvider;

public record LoginRequest(
	OAuthProvider provider,
	String idToken,
	String authorizationCode
) {
}

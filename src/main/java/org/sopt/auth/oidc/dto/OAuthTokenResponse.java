package org.sopt.auth.oidc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OAuthTokenResponse(
	@JsonProperty("refresh_token") String refreshToken,
	@JsonProperty("id_token") String idToken
) {
}

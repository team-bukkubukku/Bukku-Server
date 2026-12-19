package org.sopt.auth.oidc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AppleOAuthErrorResponse(
	@JsonProperty("error") String error
) {
}

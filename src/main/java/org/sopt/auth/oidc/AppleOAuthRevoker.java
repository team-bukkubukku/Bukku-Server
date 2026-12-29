package org.sopt.auth.oidc;

import java.util.Set;

import org.sopt.auth.exception.OAuthRevokeException;
import org.sopt.auth.oidc.dto.AppleOAuthErrorResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AppleOAuthRevoker {
	private static final String REFRESH_TOKEN_HINT = "refresh_token";
	private static final Set<String> ALREADY_INVALID_ERRORS = Set.of("invalid_token", "invalid_grant");

	private final AppleOAuthFormClient client;
	private final ObjectMapper objectMapper;

	public void revoke(String refreshToken) {
		MultiValueMap<String, String> form = client.credentialForm();

		form.add("token", refreshToken);
		form.add("token_type_hint", REFRESH_TOKEN_HINT);

		try {
			client.post(client.revokeUri(), form, Void.class);
		} catch (HttpClientErrorException e) {
			if (isAlreadyInvalid(e)) {
				return;
			}
			throw new OAuthRevokeException(e);
		} catch (RestClientException e) {
			throw new OAuthRevokeException(e);
		}
	}

	private boolean isAlreadyInvalid(HttpClientErrorException e) {
		try {
			AppleOAuthErrorResponse errorResponse =
				objectMapper.readValue(e.getResponseBodyAsString(), AppleOAuthErrorResponse.class);
			return ALREADY_INVALID_ERRORS.contains(errorResponse.error());
		} catch (JacksonException parseException) {
			return false;
		}
	}
}

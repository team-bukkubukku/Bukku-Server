package org.sopt.auth.oidc;

import org.sopt.auth.exception.OAuthAuthorizationCodeExpiredException;
import org.sopt.auth.exception.OAuthRefreshTokenExchangeException;
import org.sopt.auth.exception.InvalidOidcClaimsException;
import org.sopt.auth.exception.UnsupportedOidcProviderException;
import org.sopt.auth.oidc.dto.AppleOAuthErrorResponse;
import org.sopt.auth.oidc.dto.OAuthTokenResponse;
import org.sopt.auth.type.OAuthProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AppleOAuthRefreshTokenExchanger {
	private static final String INVALID_GRANT = "invalid_grant";

	private final AppleOAuthFormClient client;
	private final ObjectMapper objectMapper;
	private final OidcJwtDecoder oidcJwtDecoder;

	public String exchangeForRefreshToken(OAuthProvider provider, String authorizationCode, String expectedOauthId) {
		if (provider != OAuthProvider.APPLE) {
			throw new UnsupportedOidcProviderException();
		}

		MultiValueMap<String, String> form = client.credentialForm();

		form.add("grant_type", "authorization_code");
		form.add("code", authorizationCode);

		try {
			OAuthTokenResponse response = client.post(client.tokenUri(), form, OAuthTokenResponse.class);

			if (response == null || !StringUtils.hasText(response.refreshToken())
				|| !StringUtils.hasText(response.idToken())) {
				throw new OAuthRefreshTokenExchangeException();
			}
			if (!expectedOauthId.equals(oidcJwtDecoder.decodeUser(provider, response.idToken()).oauthId())) {
				throw new InvalidOidcClaimsException();
			}

			return response.refreshToken();
		} catch (HttpClientErrorException e) {
			if (isInvalidGrant(e)) {
				throw new OAuthAuthorizationCodeExpiredException(e);
			}
			throw new OAuthRefreshTokenExchangeException(e);
		} catch (RestClientException e) {
			throw new OAuthRefreshTokenExchangeException(e);
		}
	}

	private boolean isInvalidGrant(HttpClientErrorException e) {
		try {
			AppleOAuthErrorResponse errorResponse =
				objectMapper.readValue(e.getResponseBodyAsString(), AppleOAuthErrorResponse.class);
			return INVALID_GRANT.equals(errorResponse.error());
		} catch (JacksonException parseException) {
			return false;
		}
	}
}

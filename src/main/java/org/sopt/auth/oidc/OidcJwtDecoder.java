package org.sopt.auth.oidc;

import org.sopt.auth.exception.ExpiredOidcTokenException;
import org.sopt.auth.exception.InvalidOidcClaimsException;
import org.sopt.auth.exception.InvalidOidcTokenException;
import org.sopt.auth.type.OAuthProvider;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OidcJwtDecoder {

	private final OidcJwtDecoderProvider decoderProvider;

	public String extractSubject(OAuthProvider provider, String idToken) {
		try {
			return decoderProvider.get(provider.name().toLowerCase())
				.decode(idToken)
				.getSubject();
		} catch (JwtValidationException e) {
			boolean isExpired = e.getErrors().stream()
				.anyMatch(error ->
					error.getDescription() != null
						&& error.getDescription().contains("expired"));

			throw isExpired
				? new ExpiredOidcTokenException()
				: new InvalidOidcClaimsException();
		} catch (JwtException e) {
			throw new InvalidOidcTokenException(e);
		}
	}
}

package org.sopt.auth.oidc;

import java.util.Locale;

import org.sopt.auth.exception.ExpiredOidcTokenException;
import org.sopt.auth.exception.InvalidOidcClaimsException;
import org.sopt.auth.exception.InvalidOidcTokenException;
import org.sopt.auth.type.OAuthProvider;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OidcJwtDecoder {

	private final OidcJwtDecoderProvider decoderProvider;

	public DecodedOidcUser decodeUser(OAuthProvider provider, String idToken) {
		try {
			Jwt jwt = decoderProvider.get(provider.name().toLowerCase(Locale.ROOT)).decode(idToken);
			if (!StringUtils.hasText(jwt.getSubject())) {
				throw new InvalidOidcClaimsException();
			}
			String email = jwt.getClaimAsString("email");
			return new DecodedOidcUser(jwt.getSubject(), StringUtils.hasText(email) ? email : null);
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

	public record DecodedOidcUser(String oauthId, String email) {
	}
}

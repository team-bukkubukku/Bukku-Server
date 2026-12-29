package org.sopt.user.dto.response;

import org.sopt.auth.type.OAuthProvider;
import org.sopt.user.entity.User;

public record UserAccountResponse(
	String email,
	OAuthProvider oauthProvider
) {
	public static UserAccountResponse from(User user) {
		return new UserAccountResponse(user.getEmail(), user.getOauthProvider());
	}
}

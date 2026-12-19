package org.sopt.auth.jwt;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JwtClaimKeys {
	TOKEN_TYPE("type"),
	USER_ROLE("role");

	private final String key;
}

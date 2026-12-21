package org.sopt.user.dto.response;

public record TokenClaimsResult(
	Long userId,
	String userRole
) {
}

package org.sopt.user.dto.response;

import java.util.List;

public record BlockedUsersResponse(
	List<BlockedUserInfo> BlockedUsers
) {
	public record BlockedUserInfo(
		Long userId,
		String nickname,
        String profileImageUrl
	) {}
}

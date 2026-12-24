package org.sopt.user.dto.response;

public record UserBlockResponse(
        Long blockedUserId,
        String partyName,
        String nickname
) { }

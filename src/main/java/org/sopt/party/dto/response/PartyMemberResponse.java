package org.sopt.party.dto.response;

import java.util.List;

public record PartyMemberResponse(
        Long partyId,
        String partyName,
        long memberCount,
        int page,
        int size,
        int totalPages,
        boolean hasNext,
        List<MemberDetail> members
) {
    public record MemberDetail(
            Long memberId,
            String nickname,
            String recentCoordieImageUrl,
            String defaultCoordieImageUrl,
            boolean isMe
    ){}
}

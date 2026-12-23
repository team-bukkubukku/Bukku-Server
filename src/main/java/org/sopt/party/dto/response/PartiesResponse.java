package org.sopt.party.dto.response;

import java.util.List;

public record PartiesResponse(
        List<PartyInfo> parties
) {
    public record PartyInfo(
            Long partyId,
            String partyName,
            Me me,
            List<MemberInfo> members
    ){}
    public record Me(
            Long userId,
            Long memberId,
            String nickname,
            String profileImageKey
    ){}
    public record MemberInfo(
            Long userId,
            Long memberId,
            String profileImageKey
    ){}
}

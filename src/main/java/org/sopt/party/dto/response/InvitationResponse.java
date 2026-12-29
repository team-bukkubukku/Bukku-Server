package org.sopt.party.dto.response;

import java.util.List;

public record InvitationResponse(
        String partyName,
        int memberCount,
        List<MemberImage> members
) {
    public record MemberImage(
            String imageUrl
    ){}
}

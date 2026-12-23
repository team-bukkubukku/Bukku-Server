package org.sopt.party.dto.response;

public record PartyJoinResponse(
        Long partyId,
        String partyName,
        Long memberId
) { }

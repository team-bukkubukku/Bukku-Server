package org.sopt.party.dto.response;

public record PartyCreateResponse(
        Long partyId,
        String invitedCode
) {}

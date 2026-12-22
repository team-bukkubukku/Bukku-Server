package org.sopt.party.dto.request;

public record PartyCreateRequest(
    String partyName,
    String nickname,
    String profileImageKey,
    String defaultCoordeImageKey
) {}

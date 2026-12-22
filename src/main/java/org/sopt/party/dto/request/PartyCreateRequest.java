package org.sopt.party.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartyCreateRequest(
        @NotBlank
        @Size(min = 1, max = 20)
        String partyName,
        @NotBlank
        @Size(min = 2, max = 10)
        String nickname,
        @NotBlank
        String profileImageKey,
        @NotBlank
        String defaultCoordeImageKey
) {}

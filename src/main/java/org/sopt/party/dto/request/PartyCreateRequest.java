package org.sopt.party.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PartyCreateRequest(
        @NotBlank(message = "파티 이름은 필수입니다.")
        @Size(min = 1, max = 20, message = "파티 이름은 1~20자여야 합니다.")
        String partyName,
        @NotNull
        @Valid
        ProfileRequest profile
) {}

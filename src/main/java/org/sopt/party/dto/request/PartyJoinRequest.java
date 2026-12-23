package org.sopt.party.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PartyJoinRequest(
        @NotBlank(message = "초대코드는 필수입니다.")
        @Pattern(regexp = "[0-9]{8}", message = "초대 코드는 숫자 8자리여야 합니다.")
        String inviteCode,
        @NotNull
        @Valid
        ProfileRequest profile
) {}

package org.sopt.user.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserBlockRequest(
        @NotNull(message="파티 멤버 ID는 필수입니다.")
        @Positive(message = "1이상 양수여야 합니다.")
        Long blockedMemberId
) { }

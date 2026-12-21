package org.sopt.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "프로필 생성 요청")
public record UserCreateRequest(
) {
}

package org.sopt.party.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record ProfileRequest(
        @NotBlank(message="닉네임은 필수입니다.")
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        @Pattern(regexp = "\\A\\V*\\z", message = "닉네임에 줄바꿈을 사용할 수 없습니다.")
        String nickname,
        @NotBlank(message="프로필 이미지는 필수입니다.")
        String profileImageKey,
        @NotBlank
        @Schema(name = "defaultCoordieImageKey", description = "기본 코디 이미지 객체 키", example = "characters/default_2.png")
        String defaultCoordieImageKey
) {
    public ProfileRequest {
        if (nickname != null) {
            nickname = nickname.replaceAll("\\A[\\p{Zs}\\t]+|[\\p{Zs}\\t]+\\z", "");
        }
    }
}

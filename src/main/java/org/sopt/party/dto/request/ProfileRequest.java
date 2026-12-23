package org.sopt.party.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotBlank
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        @Pattern(regexp = "\\A\\V*\\z", message = "닉네임에 줄바꿈을 사용할 수 없습니다.")
        String nickname,
        @NotBlank
        String profileImageKey,
        @NotBlank
        String defaultCoordieImageKey
) {
    public ProfileRequest {
        if (nickname != null) {
            nickname = nickname.replaceAll("\\A[\\p{Zs}\\t]+|[\\p{Zs}\\t]+\\z", "");
        }
    }
}

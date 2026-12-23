package org.sopt.party.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartyCreateRequest(
        @NotBlank
        @Size(min = 1, max = 20, message = "파티 이름은 1~20자여야 합니다.")
        String partyName,
        @NotBlank
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        @Pattern(regexp = "\\A\\V*\\z", message = "닉네임에 줄바꿈을 사용할 수 없습니다.")
        String nickname,
        @NotBlank
        String profileImageKey,
        @NotBlank
        String defaultCoordieImageKey
) {
    public PartyCreateRequest {
        if (nickname != null) {
            // 줄바꿈은 보존하고 앞뒤 공백만 제거
            nickname = nickname.replaceAll("\\A[\\p{Zs}\\t]+|[\\p{Zs}\\t]+\\z", "");
        }
    }
}

package org.sopt.party.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartyNicknameRequest(
        @NotBlank(message = "초대코드는 필수입니다.")
        @Pattern(regexp = "[0-9]{8}", message = "초대 코드는 숫자 8자리여야 합니다.")
        String inviteCode,
        @NotBlank(message="닉네임은 필수입니다.")
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        @Pattern(regexp = "\\A\\V*\\z", message = "닉네임에 줄바꿈을 사용할 수 없습니다.")
        String nickname
) {
}

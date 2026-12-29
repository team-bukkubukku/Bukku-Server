package org.sopt.dressroom.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "방명록 수정 요청")
public record GuestbookUpdateRequest(
	@Schema(description = "수정할 방명록 내용 (최대 60자)", example = "오늘 코디 정말 예뻐요!", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank @Size(max = 60) String content
) {
}

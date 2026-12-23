package org.sopt.dressroom.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "코디 생성 요청")
public record CoordieCreateRequest(
	@Schema(description = "코디 제목 (최대 20자)", example = "오늘의 데일리룩", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank @Size(max = 20) String title,
	@Schema(description = "Presigned URL로 업로드한 코디 이미지 키", example = "images/550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank @Size(max = 512) @Pattern(regexp = "images/(?!.*\\.\\.).+") String imageKey
) {
}

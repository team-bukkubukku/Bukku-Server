package org.sopt.clothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "옷 추가 요청")
public record ClothesCreateRequest(
	@Schema(description = "옷 이름 (최대 20자)", example = "오버핏 블레이저", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank @Size(max = 20) String name,
	@Schema(description = "옷 분류", allowableValues = {"TOP", "BOTTOM", "OUTER"}, example = "TOP", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank String category,
	@Schema(description = "Presigned URL로 업로드한 이미지 키", example = "images/123e4567-e89b-12d3-a456-426614174000", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank @Size(max = 512) @Pattern(regexp = "images/(?!.*\\.\\.).+") String imageKey
) {
}

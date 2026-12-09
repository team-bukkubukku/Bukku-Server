package org.sopt.clothes.dto.request;

import org.sopt.clothes.entity.ClothesCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "옷 등록 요청")
public record ClothesCreateRequest(
	@Schema(description = "옷 이름", example = "베이지 트렌치코트", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "이름은 필수 입력 항목입니다.")
	@Size(max = 30, message = "이름은 30자 이하여야 합니다.")
	String name,
	@Schema(description = "업로드 완료 후 받은 이미지 객체 키", example = "images/clothes/coat123.png", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "이미지 키는 필수 입력 항목입니다.")
	@Size(max = 255, message = "이미지 키는 255자 이하여야 합니다.")
	String imageKey,
	@Schema(description = "상품 구매 링크", example = "https://shop.example.com/products/123", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "구매 링크는 필수 입력 항목입니다.")
	@Size(max = 255, message = "구매 링크는 255자 이하여야 합니다.")
	String purchaseLink,
	@Schema(description = "옷 분류", allowableValues = {"TOP", "BOTTOM"}, example = "TOP", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "카테고리는 필수 입력 항목입니다.")
	ClothesCategory category
) {
}

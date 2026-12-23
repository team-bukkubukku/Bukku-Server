package org.sopt.clothes.dto.response;

import java.util.List;

public record ClothesListResponse(List<ClothesItemResponse> clothes) {
	public record ClothesItemResponse(
		Long clothesId,
		String name,
		String imageUrl
	) {
	}
}

package org.sopt.dressroom.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

public record CoordieListResponse(
	boolean isMine,
	int totalCount,
	List<CoordieItemResponse> coordies
) {
	public record CoordieItemResponse(
		Long coordieId,
		String title,
		String imageUrl,
		Long creatorMemberId,
		@Schema(description = "만든 사람 닉네임. 파티를 나간 사용자는 null입니다.", nullable = true)
		String creatorName,
		boolean isDeletable,
		@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt
	) {
	}
}

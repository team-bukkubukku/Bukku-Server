package org.sopt.dressroom.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

public record GuestbookListResponse(
	boolean isMine,
	int totalCount,
	List<GuestbookItemResponse> guestbooks
) {
	public record GuestbookItemResponse(
		Long guestbookId,
		Long authorMemberId,
		@Schema(description = "작성자 닉네임. 파티를 나간 사용자는 null입니다.", nullable = true)
		String authorName,
		String content,
		boolean isEditable,
		boolean isDeletable,
		@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt
	) {
	}
}

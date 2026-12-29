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
		@Schema(description = "작성자 닉네임. 회원 탈퇴 시 null입니다.", nullable = true)
		String authorName,
		@Schema(description = "작성자가 현재 파티에 참여 중인지 여부")
		boolean isAuthorInParty,
		String content,
		boolean isEditable,
		boolean isDeletable,
		@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime createdAt
	) {
	}
}

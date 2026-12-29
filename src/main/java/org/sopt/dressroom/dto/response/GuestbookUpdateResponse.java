package org.sopt.dressroom.dto.response;

public record GuestbookUpdateResponse(
	Long guestbookId,
	String content
) {
}

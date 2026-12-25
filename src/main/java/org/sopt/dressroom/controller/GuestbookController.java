package org.sopt.dressroom.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.dressroom.code.SuccessCode;
import org.sopt.dressroom.dto.request.GuestbookCreateRequest;
import org.sopt.dressroom.dto.request.GuestbookUpdateRequest;
import org.sopt.dressroom.dto.response.GuestbookCreateResponse;
import org.sopt.dressroom.dto.response.GuestbookListResponse;
import org.sopt.dressroom.dto.response.GuestbookUpdateResponse;
import org.sopt.dressroom.service.GuestbookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class GuestbookController implements GuestbookApi {
	private final GuestbookService guestbookService;

	@Override
	public ResponseEntity<ApiResponse<GuestbookCreateResponse>> createGuestbook(
		Long userId,
		Long memberId,
		GuestbookCreateRequest request
	) {
		GuestbookCreateResponse response = guestbookService.createGuestbook(memberId, userId, request);
		return ResponseEntity.status(SuccessCode.GUESTBOOK_CREATED.getStatus())
			.body(ApiResponse.success(SuccessCode.GUESTBOOK_CREATED, response));
	}

	@Override
	public ResponseEntity<ApiResponse<GuestbookListResponse>> getGuestbooks(Long userId, Long memberId) {
		GuestbookListResponse response = guestbookService.getGuestbooks(memberId, userId);
		return ResponseEntity.status(SuccessCode.GUESTBOOK_LIST_FOUND.getStatus())
			.body(ApiResponse.success(SuccessCode.GUESTBOOK_LIST_FOUND, response));
	}

	@Override
	public ResponseEntity<ApiResponse<GuestbookUpdateResponse>> updateGuestbook(
		Long userId,
		Long guestbookId,
		GuestbookUpdateRequest request
	) {
		GuestbookUpdateResponse response = guestbookService.updateGuestbook(guestbookId, userId, request);
		return ResponseEntity.status(SuccessCode.GUESTBOOK_UPDATED.getStatus())
			.body(ApiResponse.success(SuccessCode.GUESTBOOK_UPDATED, response));
	}

	@Override
	public ResponseEntity<ApiResponse<Void>> deleteGuestbook(Long userId, Long guestbookId) {
		guestbookService.deleteGuestbook(guestbookId, userId);
		return ResponseEntity.status(SuccessCode.GUESTBOOK_DELETED.getStatus())
			.body(ApiResponse.success(SuccessCode.GUESTBOOK_DELETED));
	}
}

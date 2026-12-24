package org.sopt.dressroom.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.dressroom.code.SuccessCode;
import org.sopt.dressroom.dto.request.CoordieCreateRequest;
import org.sopt.dressroom.dto.response.CoordieCreateResponse;
import org.sopt.dressroom.dto.response.CoordieListResponse;
import org.sopt.dressroom.service.CoordieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CoordieController implements CoordieApi {
	private final CoordieService coordieService;

	@Override
	public ResponseEntity<ApiResponse<CoordieCreateResponse>> createCoordie(
		Long userId,
		Long memberId,
		CoordieCreateRequest request
	) {
		CoordieCreateResponse response = coordieService.createCoordie(memberId, userId, request);
		return ResponseEntity.status(SuccessCode.COORDIE_CREATED.getStatus())
			.body(ApiResponse.success(SuccessCode.COORDIE_CREATED, response));
	}

	@Override
	public ResponseEntity<ApiResponse<CoordieListResponse>> getCoordies(Long userId, Long memberId) {
		CoordieListResponse response = coordieService.getCoordies(memberId, userId);
		return ResponseEntity.status(SuccessCode.COORDIE_LIST_FOUND.getStatus())
			.body(ApiResponse.success(SuccessCode.COORDIE_LIST_FOUND, response));
	}

	@Override
	public ResponseEntity<ApiResponse<Void>> deleteCoordie(Long userId, Long coordieId) {
		coordieService.deleteCoordie(coordieId, userId);
		return ResponseEntity.status(SuccessCode.COORDIE_DELETED.getStatus())
			.body(ApiResponse.success(SuccessCode.COORDIE_DELETED));
	}
}

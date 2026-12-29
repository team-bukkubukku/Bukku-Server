package org.sopt.user.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.user.code.SuccessCode;
import org.sopt.user.dto.request.ReportRequest;
import org.sopt.user.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ReportController implements ReportControllerDocs {
	private final ReportService reportService;

	@Override
	public ResponseEntity<ApiResponse<Void>> createReport(
		@AuthenticationPrincipal Long userId,
		ReportRequest request
	) {
		reportService.createReport(userId, request.targetType(), request.targetId());
		return ResponseEntity.status(SuccessCode.REPORT_CREATED.getStatus())
			.body(ApiResponse.success(SuccessCode.REPORT_CREATED));
	}
}

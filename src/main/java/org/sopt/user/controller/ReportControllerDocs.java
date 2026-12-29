package org.sopt.user.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.user.dto.request.ReportRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "신고")
public interface ReportControllerDocs {
	@Operation(summary = "신고 접수", description = """
		targetId에 유형별 사용자, 코디, 방명록 또는 옷의 ID를 전달합니다.
		USER는 사용자 ID를 사용합니다. 본인과 본인의 콘텐츠는 신고할 수 없으며 중복 신고는 가능합니다.
		""")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "신고 접수 성공"),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청 또는 본인 신고"),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인 필요"),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "신고자 또는 신고 대상 없음")
	})
	@PostMapping(value = "/api/v1/reports", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<ApiResponse<Void>> createReport(
		@Parameter(hidden = true) Long userId,
		@Valid @RequestBody ReportRequest request
	);
}

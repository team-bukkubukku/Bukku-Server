package org.sopt.user.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.user.dto.response.UserAccountResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "프로필", description = "프로필 및 사용자 계정 정보 API")
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
public interface UserControllerDocs {
	@Operation(summary = "내 계정 정보 조회", description = "로그인한 사용자의 이메일과 소셜 로그인 제공자를 조회합니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "계정 정보 조회 성공"),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인 필요"),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "사용자 정보 없음")
	})
	@GetMapping("/account")
	ResponseEntity<ApiResponse<UserAccountResponse>> getUserAccount(
		@Parameter(hidden = true) Long userId
	);
}

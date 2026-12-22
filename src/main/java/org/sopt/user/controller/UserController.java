package org.sopt.user.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.user.code.SuccessCode;
import org.sopt.user.dto.response.UserAccountResponse;
import org.sopt.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "api/v1/users")
@RequiredArgsConstructor
public class UserController {
	private final UserService userService;

	@GetMapping(path = "/account")
	public ResponseEntity<ApiResponse<UserAccountResponse>> getUserAccount(
		@AuthenticationPrincipal Long userId
	) {
		UserAccountResponse response = userService.getUserAccount(userId);
		return ResponseEntity
			.status(HttpStatus.OK)
			.body(ApiResponse.success(SuccessCode.USER_ACCOUNT_FOUND, response));
	}
}

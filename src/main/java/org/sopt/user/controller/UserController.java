package org.sopt.user.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.user.code.SuccessCode;
import org.sopt.user.dto.response.UserAccountResponse;
import org.sopt.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UserController implements UserControllerDocs {
	private final UserService userService;

	@Override
	public ResponseEntity<ApiResponse<UserAccountResponse>> getUserAccount(
		@AuthenticationPrincipal Long userId
	) {
		UserAccountResponse response = userService.getUserAccount(userId);
		return ResponseEntity
			.status(HttpStatus.OK)
			.body(ApiResponse.success(SuccessCode.USER_ACCOUNT_FOUND, response));
	}
}

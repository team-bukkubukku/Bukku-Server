package org.sopt.auth.controller;

import org.sopt.auth.code.SuccessCode;
import org.sopt.auth.controller.dto.request.LoginRequest;
import org.sopt.auth.controller.dto.response.TokenResponse;
import org.sopt.auth.service.AuthService;
import org.sopt.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/auth")
public class AuthController {
	private final AuthService authService;

	@PostMapping(path = "/login")
	public ResponseEntity<ApiResponse<TokenResponse>> login(
		@Valid @RequestBody LoginRequest request
	) {
		TokenResponse response = authService.login(request);
		return ResponseEntity
			.status(HttpStatus.OK)
			.body(ApiResponse.success(SuccessCode.LOGIN_SUCCESS, response));
	}
}

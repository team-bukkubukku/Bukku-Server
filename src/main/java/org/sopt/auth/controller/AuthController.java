package org.sopt.auth.controller;

import org.sopt.auth.code.SuccessCode;
import org.sopt.auth.controller.dto.request.LoginRequest;
import org.sopt.auth.controller.dto.request.LogoutRequest;
import org.sopt.auth.controller.dto.request.ReissueRequest;
import org.sopt.auth.controller.dto.request.WithdrawRequest;
import org.sopt.auth.controller.dto.response.TokenResponse;
import org.sopt.auth.service.AuthService;
import org.sopt.common.response.ApiResponse;
import org.sopt.common.util.TokenExtractor;
import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.common.util.TokenHasher;
import org.sopt.user.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

	@PostMapping(path = "/reissue")
	public ResponseEntity<ApiResponse<TokenResponse>> reissue(
		@Valid @RequestBody ReissueRequest request
	) {
		return ResponseEntity
			.status(HttpStatus.OK)
			.body(ApiResponse.success(SuccessCode.TOKEN_REISSUE,
				authService.reissue(request.refreshToken())));
	}

	@SecurityRequirement(name = "bearerAuth")
	@PostMapping(path = "/logout")
	public ResponseEntity<ApiResponse<Void>> logout(
		@Parameter @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
		@Valid @RequestBody LogoutRequest request
	) {
		String accessToken = TokenExtractor.extract(authorization);
		if (accessToken == null || accessToken.isBlank()) {
			throw new InvalidTokenException();
		}
		authService.logout(accessToken, request.refreshToken());
		return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(SuccessCode.LOGOUT_SUCCESS));
	}

	@DeleteMapping(path = "/withdraw")
	public ResponseEntity<ApiResponse<Void>> withdraw(
		@AuthenticationPrincipal Long userId,
		@RequestHeader(name = HttpHeaders.AUTHORIZATION) String accessTokenWithBearer,
		@Valid @RequestBody WithdrawRequest request
	) {
		String accessTokenHash = TokenHasher.hash(TokenExtractor.extract(accessTokenWithBearer));
		String refreshTokenHash = TokenHasher.hash(request.refreshToken());

		authService.withdraw(userId, accessTokenHash, refreshTokenHash);

		return ResponseEntity
			.status(HttpStatus.OK)
			.body(ApiResponse.success(SuccessCode.USER_WITHDRAW));

	}
}

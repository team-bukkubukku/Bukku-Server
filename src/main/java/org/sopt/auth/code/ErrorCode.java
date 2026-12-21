package org.sopt.auth.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {

	INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
	TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "만료된 토큰입니다."),
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증되지 않은 사용자입니다."),
	FORBIDDEN(HttpStatus.FORBIDDEN, "권한이 없는 사용자입니다."),

	MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "가입된 회원을 찾을 수 없습니다."),

	INVALID_AUDIENCE(HttpStatus.BAD_REQUEST, "올바르지 않은 audience입니다."),
	ID_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "만료된 id_token입니다."),
	INVALID_ID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 id_token입니다."),
	INVALID_TOKEN_CLAIMS(HttpStatus.UNAUTHORIZED, "id_token 클레임이 유효하지 않습니다."),
	UNSUPPORTED_PROVIDER(HttpStatus.BAD_REQUEST, "지원하지 않는 소셜 로그인 제공자입니다."),

	OAUTH_REVOKE_FAILED(HttpStatus.BAD_GATEWAY, "소셜 로그인 연동 해제에 실패했습니다."),
	OAUTH_REFRESH_TOKEN_EXCHANGE_FAILED(HttpStatus.BAD_GATEWAY, "소셜 로그인 refresh_token 교환에 실패했습니다."),
	AUTHORIZATION_CODE_EXPIRED(HttpStatus.UNAUTHORIZED, "만료되었거나 유효하지 않은 authorization_code입니다."),
	APPLE_CLIENT_SECRET_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Apple client secret 생성에 실패했습니다.");


	private final HttpStatus status;
	private final String message;
}

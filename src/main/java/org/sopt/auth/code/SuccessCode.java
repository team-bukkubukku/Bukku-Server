package org.sopt.auth.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {

	LOGIN_SUCCESS(HttpStatus.OK, "로그인에 성공했습니다."),
	TOKEN_REISSUE(HttpStatus.OK, "토큰 재발급에 성공했습니다."),
	LOGOUT_SUCCESS(HttpStatus.OK, "로그아웃에 성공했습니다."),
	USER_WITHDRAW(HttpStatus.OK, "회원 탈퇴가 완료되었습니다.");

	private final HttpStatus status;
	private final String message;
}

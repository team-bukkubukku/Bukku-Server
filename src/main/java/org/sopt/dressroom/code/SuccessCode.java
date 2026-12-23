package org.sopt.dressroom.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
	COORDIE_CREATED(HttpStatus.CREATED, "코디 생성에 성공했습니다.");

	private final HttpStatus status;
	private final String message;
}

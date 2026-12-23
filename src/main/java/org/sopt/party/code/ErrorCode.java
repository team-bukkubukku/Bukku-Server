package org.sopt.party.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
	PARTY_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 파티입니다."),
	NOT_PARTY_MEMBER(HttpStatus.FORBIDDEN, "파티원만 접근할 수 있습니다.");

	private final HttpStatus status;
	private final String message;
}

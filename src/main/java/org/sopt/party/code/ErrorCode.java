package org.sopt.party.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
	PARTY_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "참여 중인 파티를 찾을 수 없습니다.");

	private final HttpStatus status;
	private final String message;
}

package org.sopt.clothes.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
	CLOTHES_CREATED(HttpStatus.CREATED, "새로운 옷이 추가되었습니다."),
	CLOTHES_LIST_FOUND(HttpStatus.OK, "옷 목록 조회에 성공했습니다.");

	private final HttpStatus status;
	private final String message;
}

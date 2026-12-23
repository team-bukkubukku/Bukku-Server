package org.sopt.clothes.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
	INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청 형식입니다."),
	CLOTHES_NAME_TOO_LONG(HttpStatus.BAD_REQUEST, "옷 이름은 20자 이하여야 합니다."),
	CATEGORY_REQUIRED(HttpStatus.BAD_REQUEST, "카테고리(category)는 필수입니다."),
	INVALID_CATEGORY(HttpStatus.BAD_REQUEST, "카테고리는 TOP, BOTTOM, OUTER, SHOES 중 하나여야 합니다."),
	CLOTHES_NOT_FOUND(HttpStatus.NOT_FOUND, "옷 정보를 찾을 수 없습니다.");

	private final HttpStatus status;
	private final String message;
}

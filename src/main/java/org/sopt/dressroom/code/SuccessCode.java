package org.sopt.dressroom.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
	GUESTBOOK_CREATED(HttpStatus.CREATED, "방명록 작성에 성공했습니다."),
	GUESTBOOK_LIST_FOUND(HttpStatus.OK, "방명록 목록 조회에 성공했습니다."),
	GUESTBOOK_UPDATED(HttpStatus.OK, "방명록 수정에 성공했습니다."),
	GUESTBOOK_DELETED(HttpStatus.OK, "방명록 삭제에 성공했습니다."),
	COORDIE_CREATED(HttpStatus.CREATED, "코디 생성에 성공했습니다."),
	COORDIE_LIST_FOUND(HttpStatus.OK, "코디 목록 조회에 성공했습니다."),
	COORDIE_DELETED(HttpStatus.OK, "코디 삭제에 성공했습니다.");

	private final HttpStatus status;
	private final String message;
}

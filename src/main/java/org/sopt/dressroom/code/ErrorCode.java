package org.sopt.dressroom.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
	INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청 형식입니다."),
	GUESTBOOK_CONTENT_TOO_LONG(HttpStatus.BAD_REQUEST, "방명록은 60자 이하여야 합니다."),
	GUESTBOOK_UPDATE_FORBIDDEN(HttpStatus.FORBIDDEN, "방명록 작성자만 수정할 수 있습니다."),
	GUESTBOOK_DELETE_FORBIDDEN(HttpStatus.FORBIDDEN, "방명록 작성자나 드레스룸 주인만 삭제할 수 있습니다."),
	GUESTBOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 방명록입니다."),
	COORDIE_TITLE_TOO_LONG(HttpStatus.BAD_REQUEST, "코디 제목은 20자 이하여야 합니다."),
	CANNOT_CREATE_COORDIE_FOR_SELF(HttpStatus.BAD_REQUEST, "본인에게는 코디를 만들 수 없습니다."),
	BLOCKED_USER(HttpStatus.FORBIDDEN, "차단 관계인 사용자입니다."),
	COORDIE_DELETE_FORBIDDEN(HttpStatus.FORBIDDEN, "코디를 만든 사람이나 받은 사람만 삭제할 수 있습니다."),
	COORDIE_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 코디입니다.");

	private final HttpStatus status;
	private final String message;
}

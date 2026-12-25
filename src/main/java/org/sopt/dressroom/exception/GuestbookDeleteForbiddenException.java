package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class GuestbookDeleteForbiddenException extends BaseException {
	public GuestbookDeleteForbiddenException() {
		super(ErrorCode.GUESTBOOK_DELETE_FORBIDDEN);
	}
}

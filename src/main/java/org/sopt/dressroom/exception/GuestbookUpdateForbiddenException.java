package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class GuestbookUpdateForbiddenException extends BaseException {
	public GuestbookUpdateForbiddenException() {
		super(ErrorCode.GUESTBOOK_UPDATE_FORBIDDEN);
	}
}

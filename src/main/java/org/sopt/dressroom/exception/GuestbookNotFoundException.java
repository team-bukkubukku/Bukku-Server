package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class GuestbookNotFoundException extends BaseException {
	public GuestbookNotFoundException() {
		super(ErrorCode.GUESTBOOK_NOT_FOUND);
	}
}

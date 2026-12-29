package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class ForbiddenException extends BaseException {
	public ForbiddenException() {
		super(ErrorCode.FORBIDDEN);
	}
}

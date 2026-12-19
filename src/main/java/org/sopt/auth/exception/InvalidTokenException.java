package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class InvalidTokenException extends BaseException {
	public InvalidTokenException() {
		super(ErrorCode.INVALID_TOKEN);
	}
}

package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class InvalidOidcTokenException extends BaseException {
	public InvalidOidcTokenException(Throwable cause) {
		super(ErrorCode.INVALID_ID_TOKEN, cause);
	}
}

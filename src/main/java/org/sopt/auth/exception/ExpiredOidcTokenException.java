package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class ExpiredOidcTokenException extends BaseException {
	public ExpiredOidcTokenException() {
		super(ErrorCode.ID_TOKEN_EXPIRED);
	}
}

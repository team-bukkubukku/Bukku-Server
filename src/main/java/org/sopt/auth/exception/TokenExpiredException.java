package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class TokenExpiredException extends BaseException {
	public TokenExpiredException() {
		super(ErrorCode.TOKEN_EXPIRED);
	}
}

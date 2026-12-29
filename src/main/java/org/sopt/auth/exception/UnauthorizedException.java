package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class UnauthorizedException extends BaseException {
	public UnauthorizedException() {
		super(ErrorCode.UNAUTHORIZED);
	}
}

package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class InvalidOidcClaimsException extends BaseException {
	public InvalidOidcClaimsException() {
		super(ErrorCode.INVALID_TOKEN_CLAIMS);
	}
}

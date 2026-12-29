package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class AuthorizationCodeRequiredException extends BaseException {
	public AuthorizationCodeRequiredException() {
		super(ErrorCode.AUTHORIZATION_CODE_REQUIRED);
	}
}

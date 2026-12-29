package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class OAuthAuthorizationCodeExpiredException extends BaseException {
	public OAuthAuthorizationCodeExpiredException(Throwable cause) {
		super(ErrorCode.AUTHORIZATION_CODE_EXPIRED, cause);
	}
}

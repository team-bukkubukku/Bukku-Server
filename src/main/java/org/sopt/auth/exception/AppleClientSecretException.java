package org.sopt.auth.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.auth.code.ErrorCode;

public class AppleClientSecretException extends BaseException {
	public AppleClientSecretException(Throwable cause) {
		super(ErrorCode.APPLE_CLIENT_SECRET_GENERATION_FAILED, cause);
	}
}

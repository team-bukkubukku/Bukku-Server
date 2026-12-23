package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class OAuthRevokeException extends BaseException {
	public OAuthRevokeException(Throwable cause) {
		super(ErrorCode.OAUTH_REVOKE_FAILED, cause);
	}
}

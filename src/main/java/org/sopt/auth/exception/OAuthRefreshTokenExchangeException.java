package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class OAuthRefreshTokenExchangeException extends BaseException {
	public OAuthRefreshTokenExchangeException() {
		super(ErrorCode.OAUTH_REFRESH_TOKEN_EXCHANGE_FAILED);
	}

	public OAuthRefreshTokenExchangeException(Throwable cause) {
		super(ErrorCode.OAUTH_REFRESH_TOKEN_EXCHANGE_FAILED, cause);
	}
}

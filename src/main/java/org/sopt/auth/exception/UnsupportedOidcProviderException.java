package org.sopt.auth.exception;

import org.sopt.auth.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class UnsupportedOidcProviderException extends BaseException {
	public UnsupportedOidcProviderException() {
		super(ErrorCode.UNSUPPORTED_PROVIDER);
	}
}

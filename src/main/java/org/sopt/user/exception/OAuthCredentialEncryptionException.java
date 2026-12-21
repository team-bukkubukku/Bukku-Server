package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class OAuthCredentialEncryptionException extends BaseException {
	public OAuthCredentialEncryptionException(Throwable cause) {
		super(ErrorCode.OAUTH_CREDENTIAL_ENCRYPTION_FAILED, cause);
	}
}

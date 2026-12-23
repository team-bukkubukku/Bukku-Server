package org.sopt.common.exception;

import org.sopt.common.code.ResultCode;

import lombok.Getter;
import org.sopt.common.code.ResultCode;

@Getter
public class BaseException extends RuntimeException {
	private final ResultCode errorCode;

	public BaseException(ResultCode errorCode) {
		super(errorCode.getMessage());
		this.errorCode = errorCode;
	}

	protected BaseException(ResultCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	protected BaseException(ResultCode code, Throwable cause) {
		super(code.getMessage(), cause);
		this.errorCode = code;
	}
}

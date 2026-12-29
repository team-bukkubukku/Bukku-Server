package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class BlockedUserException extends BaseException {
	public BlockedUserException(String message) {
		super(ErrorCode.BLOCKED_USER, message);
	}
}

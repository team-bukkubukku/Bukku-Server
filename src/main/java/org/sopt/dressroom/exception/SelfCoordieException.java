package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class SelfCoordieException extends BaseException {
	public SelfCoordieException() {
		super(ErrorCode.CANNOT_CREATE_COORDIE_FOR_SELF);
	}
}

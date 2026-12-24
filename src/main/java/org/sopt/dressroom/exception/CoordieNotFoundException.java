package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class CoordieNotFoundException extends BaseException {
	public CoordieNotFoundException() {
		super(ErrorCode.COORDIE_NOT_FOUND);
	}
}

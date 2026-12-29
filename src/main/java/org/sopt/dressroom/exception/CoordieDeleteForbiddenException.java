package org.sopt.dressroom.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.dressroom.code.ErrorCode;

public class CoordieDeleteForbiddenException extends BaseException {
	public CoordieDeleteForbiddenException() {
		super(ErrorCode.COORDIE_DELETE_FORBIDDEN);
	}
}

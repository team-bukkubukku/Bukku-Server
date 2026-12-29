package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class ReportTargetNotFoundException extends BaseException {
	public ReportTargetNotFoundException() {
		super(ErrorCode.REPORT_TARGET_NOT_FOUND);
	}
}

package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class SelfReportException extends BaseException {
	public SelfReportException() {
		super(ErrorCode.CANNOT_REPORT_SELF);
	}
}

package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class AlreadyBlockException extends BaseException {
    public AlreadyBlockException() {super(ErrorCode.ALREADY_BLOCKED);}
}

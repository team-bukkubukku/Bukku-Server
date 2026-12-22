package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class SelfBlockException extends BaseException {
    public SelfBlockException() {super(ErrorCode.CANNOT_BLOCK_SELF);}
}

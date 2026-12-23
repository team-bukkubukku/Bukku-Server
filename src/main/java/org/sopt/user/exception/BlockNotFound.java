package org.sopt.user.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.user.code.ErrorCode;

public class BlockNotFound extends BaseException {
    public BlockNotFound() {
        super(ErrorCode.BLOCK_NOT_FOUND);
    }
}

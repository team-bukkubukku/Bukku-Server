package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class DuplicateNicknameException extends BaseException {
    public DuplicateNicknameException() {
        super(ErrorCode.DUPLICATE_NICKNAME);
    }
}

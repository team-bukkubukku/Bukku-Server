package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class AlreadyLeftPartyException extends BaseException {
    public AlreadyLeftPartyException() {
        super(ErrorCode.ALREADY_LEFT_PARTY);
    }
}

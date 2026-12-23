package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class AlreadyInPartyException extends BaseException {
    public AlreadyInPartyException() {
        super(ErrorCode.ALREADY_PARTY_MEMBER);
    }
}

package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class AlreadyInParty extends BaseException {
    public AlreadyInParty() {
        super(ErrorCode.ALREADY_PARTY_MEMBER);
    }
}

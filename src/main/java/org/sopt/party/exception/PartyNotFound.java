package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class PartyNotFound extends BaseException {
    public PartyNotFound() {
        super(ErrorCode.PARTY_NOT_FOUND);
    }
}

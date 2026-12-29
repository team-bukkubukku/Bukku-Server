package org.sopt.party.exception;

import lombok.Getter;
import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

@Getter
public class AlreadyInPartyException extends BaseException {
    private final Long partyId;
    public AlreadyInPartyException() {
        this(null);
    }
    public AlreadyInPartyException(Long partyId) {
        super(ErrorCode.ALREADY_PARTY_MEMBER);
        this.partyId = partyId;
    }
}

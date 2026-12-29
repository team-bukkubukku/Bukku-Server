package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class PartyNotFoundException extends BaseException {
	public PartyNotFoundException() {
		super(ErrorCode.PARTY_NOT_FOUND);
	}
}

package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class PartyMemberNotFoundException extends BaseException {
	public PartyMemberNotFoundException() {
		super(ErrorCode.PARTY_MEMBER_NOT_FOUND);
	}

	public PartyMemberNotFoundException(String message) {
		super(ErrorCode.PARTY_MEMBER_NOT_FOUND, message);
	}
}

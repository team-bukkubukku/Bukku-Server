package org.sopt.party.exception;

import org.sopt.common.exception.BaseException;
import org.sopt.party.code.ErrorCode;

public class NotPartyMemberException extends BaseException {
	public NotPartyMemberException() {
		super(ErrorCode.NOT_PARTY_MEMBER);
	}

	public NotPartyMemberException(String message) {
		super(ErrorCode.NOT_PARTY_MEMBER, message);
	}
}

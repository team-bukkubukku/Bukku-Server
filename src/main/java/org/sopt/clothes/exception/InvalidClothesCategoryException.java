package org.sopt.clothes.exception;

import org.sopt.clothes.code.ErrorCode;
import org.sopt.common.exception.BaseException;

public class InvalidClothesCategoryException extends BaseException {
	private static final String MESSAGE = "옷 추가는 TOP, BOTTOM, OUTER 카테고리만 가능합니다.";

	public InvalidClothesCategoryException() {
		super(ErrorCode.INVALID_CATEGORY, MESSAGE);
	}
}

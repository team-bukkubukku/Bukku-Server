package org.sopt.party.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
    INVALID_PARTY_NAME(HttpStatus.BAD_REQUEST, "유효하지 않은 파티 이름입니다.");

    private final HttpStatus status;
    private final String message;
}

package org.sopt.party.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {
    ALREADY_PARTY_MEMBER(HttpStatus.CONFLICT, "이미 해당 파티에 참여 중입니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "파티에 이미 해당 닉네임이 존재합니다."),
    PARTY_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 파티를 찾을 수 없습니다."),
    NOT_PARTY_MEMBER(HttpStatus.FORBIDDEN, "파티 멤버만 접근할 수 있습니다."),
    PARTY_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "참여 중인 파티를 찾을 수 없습니다."),
    ALREADY_LEFT_PARTY(HttpStatus.CONFLICT, "이미 해당 파티에서 나갔습니다.");

    private final HttpStatus status;
    private final String message;
}

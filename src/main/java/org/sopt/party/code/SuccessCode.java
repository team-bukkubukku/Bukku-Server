package org.sopt.party.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
    PARTY_PROFILE_UPDATED(HttpStatus.OK, "파티 프로필이 수정되었습니다."),
    PARTY_CREATED(HttpStatus.CREATED, "파티가 성공적으로 생성되었습니다."),
    PARTIES_RETRIEVED(HttpStatus.OK, "파티 목록이 성공적으로 조회되었습니다."),
    PARTY_INVITATION_RETRIEVED(HttpStatus.OK, "파티 초대장을 조회했습니다."),
    PARTY_JOINED(HttpStatus.CREATED, "파티에 성공적으로 가입되었습니다."),
    NICKNAME_AVAILABILITY_CHECKED(HttpStatus.OK, "닉네임 사용 가능 여부가 조회되었습니다."),
    INVITECODE_RETREIVED(HttpStatus.OK, "해당 파티의 초대코드가 조회되었습니다."),
    PARTY_MEMBERS_RETRIEVED(HttpStatus.OK,"파티원 목록 조회에 성공하였습니다."),
    PARTY_MEMBER_LEFT(HttpStatus.OK, "해당 파티에서 성공적으로 나갔습니다.");

    private final HttpStatus status;
    private final String message;
}

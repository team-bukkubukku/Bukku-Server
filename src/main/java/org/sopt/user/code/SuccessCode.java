package org.sopt.user.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
	MEMBER_FOUND(HttpStatus.OK, "사용자 정보 조회에 성공하였습니다."),
	MEMBER_REGISTER(HttpStatus.CREATED, "회원가입이 완료되었습니다."),
	MEMBER_WITHDRAW(HttpStatus.OK, "회원 탈퇴가 완료되었습니다."),
	MEMBER_NICKNAME_UPDATED(HttpStatus.OK, "닉네임 변경이 완료되었습니다."),
	PROFILE_IMAGE_UPLOAD_URL_ISSUED(HttpStatus.OK, "프로필 이미지 업로드 URL 발급에 성공했습니다."),
	PROFILE_IMAGE_UPDATED(HttpStatus.OK, "프로필 이미지 변경이 완료되었습니다."),
	PROFILE_IMAGE_RESET(HttpStatus.OK, "프로필 이미지가 기본 이미지로 변경되었습니다."),
	ACTIVITY_SUMMARY_FOUND(HttpStatus.OK, "월간 활동 요약 조회에 성공하였습니다."),
	USER_CREATED(HttpStatus.CREATED, "프로필이 생성되었습니다."),
    USER_BLOCKED(HttpStatus.CREATED, "사용자를 차단하였습니다."),
    USER_UNBLOCKED(HttpStatus.OK, "사용자를 차단 해제하였습니다."),
	USER_ACCOUNT_FOUND(HttpStatus.OK, "사용자 계정 정보 조회에 성공했습니다."),
	BLOCKED_USERS_FOUND(HttpStatus.OK, "차단한 사용자 목록 조회에 성공했습니다."),
	REPORT_CREATED(HttpStatus.CREATED, "신고가 접수되었습니다.");

	private final HttpStatus status;
	private final String message;
}

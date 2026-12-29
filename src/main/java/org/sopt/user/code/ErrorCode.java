package org.sopt.user.code;

import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements ResultCode {

	USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자 정보가 존재하지 않습니다."),
	ALREADY_REGISTERED_USER(HttpStatus.CONFLICT, "이미 가입된 회원입니다."),
	REQUIRED_AGREEMENT_NOT_ACCEPTED(HttpStatus.BAD_REQUEST, "필수 약관에 모두 동의해야 합니다."),
	INVALID_TIME_ZONE(HttpStatus.BAD_REQUEST, "Time-Zone 헤더 값이 올바르지 않습니다."),
	UNSUPPORTED_IMAGE_FILE_EXTENSION(HttpStatus.BAD_REQUEST, "지원하지 않는 이미지 파일 확장자입니다."),
	OAUTH_CREDENTIAL_ENCRYPTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "소셜 로그인 자격 증명 암복호화에 실패했습니다."),
	AUTHORIZATION_CODE_REQUIRED(HttpStatus.BAD_REQUEST, "저장된 소셜 로그인 연동 정보가 없어 authorization_code가 필요합니다."),
	USER_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 프로필을 생성하셨습니다."),
    CANNOT_BLOCK_SELF(HttpStatus.BAD_REQUEST, "본인은 차단할 수 없습니다."),
    ALREADY_BLOCKED(HttpStatus.CONFLICT, "이미 차단한 사용자입니다."),
    BLOCK_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 사용자의 차단 내역을 찾을 수 없습니다."),
    REPORT_TARGET_NOT_FOUND(HttpStatus.NOT_FOUND, "신고 대상이 존재하지 않습니다."),
	CANNOT_REPORT_SELF(HttpStatus.BAD_REQUEST, "본인 또는 본인의 콘텐츠는 신고할 수 없습니다."),;

	private final HttpStatus status;
	private final String message;

}

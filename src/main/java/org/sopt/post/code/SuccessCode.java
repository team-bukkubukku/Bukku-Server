package org.sopt.post.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.sopt.common.code.ResultCode;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessCode implements ResultCode {
	SUCCESS(HttpStatus.CREATED, "좋아요 등록에 성공했습니다."),
	LIKE_DELETED(HttpStatus.OK, "좋아요 삭제에 성공했습니다."),

    // 게시글
    POST_CREATED(HttpStatus.CREATED, "게시물이 성공적으로 생성되었습니다."),
    POST_RETRIEVED(HttpStatus.OK, "게시물 상세 조회에 성공했습니다."),
    // 댓글
    COMMENT_CREATED(HttpStatus.CREATED, "댓글 작성에 성공했습니다."),
    COMMENT_RETRIEVED(HttpStatus.OK, "댓글 조회에 성공했습니다."),
    // 피드
    FEED_RETRIEVED(HttpStatus.OK, "피드가 성공적으로 조회되었습니다.");

	private final HttpStatus status;
	private final String message;
}

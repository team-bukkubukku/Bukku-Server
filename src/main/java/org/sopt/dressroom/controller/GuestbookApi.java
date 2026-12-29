package org.sopt.dressroom.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.dressroom.dto.request.GuestbookCreateRequest;
import org.sopt.dressroom.dto.request.GuestbookUpdateRequest;
import org.sopt.dressroom.dto.response.GuestbookCreateResponse;
import org.sopt.dressroom.dto.response.GuestbookListResponse;
import org.sopt.dressroom.dto.response.GuestbookUpdateResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "방명록", description = "파티 멤버의 드레스룸에 방명록을 남기고 조회하거나 수정, 삭제합니다.")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public interface GuestbookApi {
	@PostMapping(value = "/members/{memberId}/guestbooks", consumes = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "방명록 생성", description = "같은 파티 멤버의 드레스룸에 방명록을 남깁니다. 차단 멤버에게는 남길 수 없습니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "방명록 생성 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 생성 성공", value = "{\"status\":201,\"code\":\"GUESTBOOK_CREATED\",\"message\":\"방명록 작성에 성공했습니다.\",\"data\":{\"guestbookId\":1,\"createdAt\":\"2026-12-21T15:00:00\"}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"),
			@ExampleObject(name = "방명록 길이 초과", value = "{\"status\":400,\"code\":\"GUESTBOOK_CONTENT_TOO_LONG\",\"message\":\"방명록은 60자 이하여야 합니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "같은 파티 멤버가 아님 또는 차단 멤버", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "같은 파티 멤버가 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"같은 파티 멤버의 드레스룸에만 방명록을 남길 수 있습니다.\",\"data\":null}"),
			@ExampleObject(name = "차단 멤버", value = "{\"status\":403,\"code\":\"BLOCKED_USER\",\"message\":\"차단 관계인 사용자에게는 방명록을 남길 수 없습니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 멤버 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "파티 멤버 없음", value = "{\"status\":404,\"code\":\"PARTY_MEMBER_NOT_FOUND\",\"message\":\"존재하지 않는 파티 멤버입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<GuestbookCreateResponse>> createGuestbook(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "방명록을 받는 파티 멤버 ID", example = "1") @PathVariable Long memberId,
		@Valid @RequestBody GuestbookCreateRequest request
	);

	@GetMapping("/members/{memberId}/guestbooks")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "방명록 목록 조회", description = "파티 멤버가 받은 방명록을 최신순으로 조회합니다. 차단 멤버의 드레스룸은 볼 수 없고, 차단 멤버가 쓴 방명록은 목록과 총 개수에서 제외됩니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "방명록 목록 조회 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 목록", value = "{\"status\":200,\"code\":\"GUESTBOOK_LIST_FOUND\",\"message\":\"방명록 목록 조회에 성공했습니다.\",\"data\":{\"isMine\":false,\"totalCount\":1,\"guestbooks\":[{\"guestbookId\":2,\"authorMemberId\":3,\"authorName\":\"이서연\",\"isAuthorInParty\":true,\"content\":\"오늘 스타일 너무 멋져요!\",\"isEditable\":true,\"isDeletable\":true,\"createdAt\":\"2026-12-20T18:30:00\"}]}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "같은 파티 멤버가 아님 또는 차단 멤버", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "같은 파티 멤버가 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"같은 파티 멤버의 드레스룸만 볼 수 있습니다.\",\"data\":null}"),
			@ExampleObject(name = "차단 멤버", value = "{\"status\":403,\"code\":\"BLOCKED_USER\",\"message\":\"차단 관계인 사용자의 드레스룸은 볼 수 없습니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 멤버 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "파티 멤버 없음", value = "{\"status\":404,\"code\":\"PARTY_MEMBER_NOT_FOUND\",\"message\":\"존재하지 않는 파티 멤버입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<GuestbookListResponse>> getGuestbooks(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "드레스룸 주인의 파티 멤버 ID", example = "1") @PathVariable Long memberId
	);

	@PatchMapping(value = "/guestbooks/{guestbookId}", consumes = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "방명록 수정", description = "방명록 내용을 수정합니다. 작성자만 수정할 수 있습니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "방명록 수정 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 수정 성공", value = "{\"status\":200,\"code\":\"GUESTBOOK_UPDATED\",\"message\":\"방명록 수정에 성공했습니다.\",\"data\":{\"guestbookId\":1,\"content\":\"오늘 코디 정말 예뻐요!\"}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"),
			@ExampleObject(name = "방명록 길이 초과", value = "{\"status\":400,\"code\":\"GUESTBOOK_CONTENT_TOO_LONG\",\"message\":\"방명록은 60자 이하여야 합니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "수정 권한 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "수정 권한 없음", value = "{\"status\":403,\"code\":\"GUESTBOOK_UPDATE_FORBIDDEN\",\"message\":\"방명록 작성자만 수정할 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "방명록 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 없음", value = "{\"status\":404,\"code\":\"GUESTBOOK_NOT_FOUND\",\"message\":\"존재하지 않는 방명록입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<GuestbookUpdateResponse>> updateGuestbook(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "방명록 ID", example = "1") @PathVariable Long guestbookId,
		@Valid @RequestBody GuestbookUpdateRequest request
	);

	@DeleteMapping("/guestbooks/{guestbookId}")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "방명록 삭제", description = "방명록을 삭제합니다. 작성자와 드레스룸 주인만 삭제할 수 있습니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "방명록 삭제 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 삭제 성공", value = "{\"status\":200,\"code\":\"GUESTBOOK_DELETED\",\"message\":\"방명록 삭제에 성공했습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "삭제 권한 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "삭제 권한 없음", value = "{\"status\":403,\"code\":\"GUESTBOOK_DELETE_FORBIDDEN\",\"message\":\"방명록 작성자나 드레스룸 주인만 삭제할 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "방명록 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "방명록 없음", value = "{\"status\":404,\"code\":\"GUESTBOOK_NOT_FOUND\",\"message\":\"존재하지 않는 방명록입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<Void>> deleteGuestbook(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "방명록 ID", example = "1") @PathVariable Long guestbookId
	);
}

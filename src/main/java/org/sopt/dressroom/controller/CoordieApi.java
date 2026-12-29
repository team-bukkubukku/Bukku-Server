package org.sopt.dressroom.controller;

import org.sopt.common.response.ApiResponse;
import org.sopt.dressroom.dto.request.CoordieCreateRequest;
import org.sopt.dressroom.dto.response.CoordieCreateResponse;
import org.sopt.dressroom.dto.response.CoordieListResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

@Tag(name = "코디", description = "파티 멤버에게 코디를 만들어주거나 파티 멤버의 코디 목록을 조회하고, 코디를 삭제합니다.")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public interface CoordieApi {
	@PostMapping(value = "/members/{memberId}/coordies", consumes = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "코디 생성", description = "같은 파티 멤버에게 코디를 만들어줍니다. 본인이나 차단 멤버에게는 만들 수 없습니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "코디 생성 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "코디 생성 성공", value = "{\"status\":201,\"code\":\"COORDIE_CREATED\",\"message\":\"코디 생성에 성공했습니다.\",\"data\":{\"coordieId\":1,\"createdAt\":\"2026-12-21T14:00:00\"}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"),
			@ExampleObject(name = "제목 길이 초과", value = "{\"status\":400,\"code\":\"COORDIE_TITLE_TOO_LONG\",\"message\":\"코디 제목은 20자 이하여야 합니다.\",\"data\":null}"),
			@ExampleObject(name = "본인에게 생성", value = "{\"status\":400,\"code\":\"CANNOT_CREATE_COORDIE_FOR_SELF\",\"message\":\"본인에게는 코디를 만들 수 없습니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "같은 파티 멤버가 아님 또는 차단 멤버", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "같은 파티 멤버가 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"같은 파티 멤버에게만 코디를 만들 수 있습니다.\",\"data\":null}"),
			@ExampleObject(name = "차단 멤버", value = "{\"status\":403,\"code\":\"BLOCKED_USER\",\"message\":\"차단 관계인 사용자에게는 코디를 만들 수 없습니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 멤버 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "파티 멤버 없음", value = "{\"status\":404,\"code\":\"PARTY_MEMBER_NOT_FOUND\",\"message\":\"존재하지 않는 파티 멤버입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<CoordieCreateResponse>> createCoordie(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "코디를 받는 파티 멤버 ID", example = "1") @PathVariable Long memberId,
		@Valid @RequestBody CoordieCreateRequest request
	);

	@GetMapping("/members/{memberId}/coordies")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "코디 목록 조회", description = "파티 멤버가 받은 코디를 최신순으로 조회합니다. 차단 멤버의 드레스룸은 볼 수 없고, 차단 멤버가 만든 코디는 목록과 총 개수에서 제외됩니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "코디 목록 조회 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "코디 목록", value = "{\"status\":200,\"code\":\"COORDIE_LIST_FOUND\",\"message\":\"코디 목록 조회에 성공했습니다.\",\"data\":{\"isMine\":false,\"totalCount\":1,\"coordies\":[{\"coordieId\":5,\"title\":\"오늘의 데일리룩\",\"imageUrl\":\"https://bucket.s3.ap-northeast-2.amazonaws.com/images/550e8400-e29b-41d4-a716-446655440000\",\"creatorMemberId\":3,\"creatorName\":\"김민수\",\"isCreatorInParty\":true,\"isDeletable\":true,\"createdAt\":\"2026-12-20T15:30:00\"}]}}"))),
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
	ResponseEntity<ApiResponse<CoordieListResponse>> getCoordies(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "드레스룸 주인의 파티 멤버 ID", example = "1") @PathVariable Long memberId
	);

	@DeleteMapping("/coordies/{coordieId}")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "코디 삭제", description = "코디를 삭제합니다. 코디를 만든 사람과 받은 사람만 삭제할 수 있습니다.")
	@ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "코디 삭제 성공", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "코디 삭제 성공", value = "{\"status\":200,\"code\":\"COORDIE_DELETED\",\"message\":\"코디 삭제에 성공했습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "잘못된 요청", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
			@ExampleObject(name = "토큰 없음", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"),
			@ExampleObject(name = "잘못된 토큰", value = "{\"status\":401,\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 토큰입니다.\",\"data\":null}"),
			@ExampleObject(name = "만료된 토큰", value = "{\"status\":401,\"code\":\"TOKEN_EXPIRED\",\"message\":\"만료된 토큰입니다.\",\"data\":null}")
		})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "삭제 권한 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "삭제 권한 없음", value = "{\"status\":403,\"code\":\"COORDIE_DELETE_FORBIDDEN\",\"message\":\"코디를 만든 사람이나 받은 사람만 삭제할 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "코디 없음", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "코디 없음", value = "{\"status\":404,\"code\":\"COORDIE_NOT_FOUND\",\"message\":\"존재하지 않는 코디입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<Void>> deleteCoordie(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "코디 ID", example = "1") @PathVariable Long coordieId
	);
}

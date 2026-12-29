package org.sopt.clothes.controller;

import org.sopt.clothes.dto.request.ClothesCreateRequest;
import org.sopt.clothes.dto.response.ClothesCreateResponse;
import org.sopt.clothes.dto.response.ClothesListResponse;
import org.sopt.clothes.entity.ClothesCategory;
import org.sopt.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "옷", description = "파티 옷장에 옷을 추가하거나 카테고리별로 옷 목록을 조회합니다.")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public interface ClothesApi {
	@PostMapping(value = "/parties/{partyId}/clothes", consumes = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "옷 추가", description = "파티 옷장에 옷을 추가합니다. 신발(\"SHOES\") 카테고리는 추가할 수 없습니다.")
	@io.swagger.v3.oas.annotations.responses.ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "옷 추가 성공", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷 추가 성공", value = "{\"status\":201,\"code\":\"CLOTHES_CREATED\",\"message\":\"새로운 옷이 추가되었습니다.\",\"data\":{\"clothesId\":6}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {@io.swagger.v3.oas.annotations.media.ExampleObject(name = "필수값 누락 또는 JSON 형식 오류", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"), @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷 이름 길이 초과", value = "{\"status\":400,\"code\":\"CLOTHES_NAME_TOO_LONG\",\"message\":\"옷 이름은 20자 이하여야 합니다.\",\"data\":null}"), @io.swagger.v3.oas.annotations.media.ExampleObject(name = "잘못된 카테고리", value = "{\"status\":400,\"code\":\"INVALID_CATEGORY\",\"message\":\"옷 추가는 TOP, BOTTOM, OUTER 카테고리만 가능합니다.\",\"data\":null}")})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "인증 필요", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "파티 멤버가 아님", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티 멤버 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"파티 멤버만 옷을 추가할 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 없음", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티 없음", value = "{\"status\":404,\"code\":\"PARTY_NOT_FOUND\",\"message\":\"해당 파티를 찾을 수 없습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<ClothesCreateResponse>> createClothes(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "파티 ID", example = "1") @PathVariable Long partyId,
		@Valid @RequestBody ClothesCreateRequest request
	);

	@GetMapping("/parties/{partyId}/clothes")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "옷 목록 조회", description = "파티 옷장에서 해당 카테고리의 옷을 최신순으로 조회합니다. 옷이 없으면 빈 배열을 반환합니다.")
	@io.swagger.v3.oas.annotations.responses.ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "옷 목록 조회 성공", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷 목록", value = "{\"status\":200,\"code\":\"CLOTHES_LIST_FOUND\",\"message\":\"옷 목록 조회에 성공했습니다.\",\"data\":{\"clothes\":[{\"clothesId\":1,\"name\":\"오버핏 블레이저\",\"imageUrl\":\"https://bucket.s3.ap-northeast-2.amazonaws.com/images/123e4567-e89b-12d3-a456-426614174000\"}]}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {@io.swagger.v3.oas.annotations.media.ExampleObject(name = "카테고리 누락", value = "{\"status\":400,\"code\":\"CATEGORY_REQUIRED\",\"message\":\"카테고리(category)는 필수입니다.\",\"data\":null}"), @io.swagger.v3.oas.annotations.media.ExampleObject(name = "잘못된 카테고리", value = "{\"status\":400,\"code\":\"INVALID_CATEGORY\",\"message\":\"카테고리는 TOP, BOTTOM, OUTER, SHOES 중 하나여야 합니다.\",\"data\":null}")})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "인증 필요", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "파티 멤버가 아님", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티 멤버 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"파티 멤버만 옷장을 볼 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 없음", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티 없음", value = "{\"status\":404,\"code\":\"PARTY_NOT_FOUND\",\"message\":\"해당 파티를 찾을 수 없습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<ClothesListResponse>> getClothes(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "파티 ID", example = "1") @PathVariable Long partyId,
		@Parameter(description = "옷 분류", example = "TOP") @RequestParam ClothesCategory category
	);
}

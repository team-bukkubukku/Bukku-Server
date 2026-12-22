package org.sopt.clothes.controller;

import org.sopt.clothes.dto.request.ClothesCreateRequest;
import org.sopt.clothes.dto.response.ClothesCreateResponse;
import org.sopt.clothes.dto.response.ClothesListResponse;
import org.sopt.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "옷", description = "파티 옷장에 옷을 추가하고 카테고리별 목록을 조회합니다.")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public interface ClothesApi {
	@PostMapping(value = "/parties/{partyId}/clothes", consumes = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "옷 추가", description = "파티 옷장에 옷을 추가합니다. SHOES 카테고리는 추가할 수 없습니다.")
	@io.swagger.v3.oas.annotations.responses.ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "옷 추가 성공", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷 추가 성공", value = "{\"status\":201,\"code\":\"CLOTHES_CREATED\",\"message\":\"새로운 옷이 추가되었습니다.\",\"data\":{\"clothesId\":6}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {@io.swagger.v3.oas.annotations.media.ExampleObject(name = "필수값 누락 또는 JSON 형식 오류", value = "{\"status\":400,\"code\":\"INVALID_REQUEST\",\"message\":\"잘못된 요청 형식입니다.\",\"data\":null}"), @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷 이름 길이 초과", value = "{\"status\":400,\"code\":\"CLOTHES_NAME_TOO_LONG\",\"message\":\"옷 이름은 20자 이하여야 합니다.\",\"data\":null}"), @io.swagger.v3.oas.annotations.media.ExampleObject(name = "잘못된 카테고리", value = "{\"status\":400,\"code\":\"INVALID_CATEGORY\",\"message\":\"옷 추가는 TOP, BOTTOM, OUTER 카테고리만 가능합니다.\",\"data\":null}")})),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "인증 필요", value = "{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"인증되지 않은 사용자입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "파티원이 아님", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티원 아님", value = "{\"status\":403,\"code\":\"NOT_PARTY_MEMBER\",\"message\":\"파티원만 옷을 추가할 수 있습니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 없음", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "파티 없음", value = "{\"status\":404,\"code\":\"PARTY_NOT_FOUND\",\"message\":\"존재하지 않는 파티입니다.\",\"data\":null}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<ClothesCreateResponse>> createClothes(
		@Parameter(hidden = true) @AuthenticationPrincipal Long userId,
		@Parameter(description = "파티 ID", example = "1") @PathVariable Long partyId,
		@Valid @RequestBody ClothesCreateRequest request
	);

	@GetMapping("/clothes")
	@Operation(summary = "내 옷 목록 조회", description = "등록된 옷을 상의(top)와 하의(bottom)로 구분해 조회합니다(List)")
	@io.swagger.v3.oas.annotations.responses.ApiResponses({
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "옷 목록 조회 성공", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "옷장 목록", value = "{\"status\":200,\"code\":\"CLOTHES_LIST_FOUND\",\"message\":\"옷 목록 조회에 성공했습니다.\",\"data\":{\"top\":[{\"clothesId\":103,\"name\":\"베이지 트렌치코트\",\"imageUrl\":\"https://images.example.com/clothes/trench-coat.png\",\"purchaseLink\":\"https://shop.example.com/products/coat-123\"}],\"bottom\":[{\"clothesId\":87,\"name\":\"네이비 슬랙스\",\"imageUrl\":\"https://images.example.com/clothes/navy-slacks.png\",\"purchaseLink\":\"https://shop.example.com/products/pants-87\"}]}}"))),
		@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "예상하지 못한 서버 오류", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @io.swagger.v3.oas.annotations.media.ExampleObject(name = "서버 오류", value = "{\"status\":500,\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"예상하지 못한 서버 에러\",\"data\":null}")))
	})
	ResponseEntity<ApiResponse<ClothesListResponse>> getClothes();
}

package org.sopt.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.sopt.common.response.ApiResponse;
import org.sopt.user.dto.request.UserBlockRequest;
import org.sopt.user.dto.request.UserUnBlockRequest;
import org.sopt.user.dto.response.BlockedUsersResponse;
import org.sopt.user.dto.response.UserBlockResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "프로필", description = "프로필 및 사용자 차단 API")
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
public interface UserBlockControllerDocs {

    @Operation(
            summary = "사용자 차단",
            description = "지정한 사용자를 차단합니다. 본인 차단과 중복 차단은 허용하지 않습니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "사용자 차단 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청 또는 본인 차단"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인 필요"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "대상 사용자 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 차단한 사용자"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "서버 내부 오류")
    })
    @PostMapping(value = "/blocks", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ApiResponse<UserBlockResponse>> block(
            @Parameter(hidden = true) Long userId,
            @Valid @RequestBody UserBlockRequest request
    );

    @Operation(summary = "사용자 차단 해제", description = "내가 차단한 사용자의 차단을 해제합니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "차단 해제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인 필요"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "차단 기록 없음")
    })
    @DeleteMapping("/blocks")
    ResponseEntity<ApiResponse<Void>> unblock(
            @Parameter(hidden = true) Long userId,
            @Valid @RequestBody UserUnBlockRequest request
    );

    @GetMapping("blocks")
    ResponseEntity<ApiResponse<BlockedUsersResponse>> getBlockedUsers(
        @Parameter(hidden = true) Long userId
    );
}

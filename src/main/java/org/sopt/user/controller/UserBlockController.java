package org.sopt.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sopt.user.code.SuccessCode;
import org.sopt.common.response.ApiResponse;
import org.sopt.user.dto.request.UserBlockRequest;
import org.sopt.user.dto.response.UserBlockResponse;
import org.sopt.user.service.UserBlockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserBlockController implements UserApi{
    private final UserBlockService userBlockService;

    @Override
    public ResponseEntity<ApiResponse<UserBlockResponse>> block(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UserBlockRequest request
    ){
        UserBlockResponse response = userBlockService.block(userId, request.blockedUserId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success((SuccessCode.USER_BLOCKED), response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> unblock(
            @AuthenticationPrincipal Long userId,
            UserBlockRequest request
    ) {
        userBlockService.unblock(userId, request.blockedUserId());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.USER_UNBLOCKED));
    }
}

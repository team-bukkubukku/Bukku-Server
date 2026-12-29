package org.sopt.user.controller;

import lombok.RequiredArgsConstructor;
import org.sopt.user.code.SuccessCode;
import org.sopt.common.response.ApiResponse;
import org.sopt.user.dto.request.UserBlockRequest;
import org.sopt.user.dto.request.UserUnBlockRequest;
import org.sopt.user.dto.response.BlockedUsersResponse;
import org.sopt.user.dto.response.UserBlockResponse;
import org.sopt.user.service.UserBlockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserBlockController implements UserBlockControllerDocs {
    private final UserBlockService userBlockService;

    @Override
    public ResponseEntity<ApiResponse<UserBlockResponse>> block(
            @AuthenticationPrincipal Long userId,
            UserBlockRequest request
    ){
        UserBlockResponse response = userBlockService.block(userId, request.blockedMemberId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success((SuccessCode.USER_BLOCKED), response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> unblock(
            @AuthenticationPrincipal Long userId,
            UserUnBlockRequest request
    ) {
        userBlockService.unblock(userId, request.blockedUserId());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.USER_UNBLOCKED));
    }

    @Override
    public ResponseEntity<ApiResponse<BlockedUsersResponse>> getBlockedUsers(
        @AuthenticationPrincipal Long userId
    ) {
        BlockedUsersResponse response = userBlockService.getBlockedUsers(userId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(ApiResponse.success((SuccessCode.BLOCKED_USERS_FOUND), response));
    }
}

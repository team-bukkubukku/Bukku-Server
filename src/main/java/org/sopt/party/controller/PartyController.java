package org.sopt.party.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.sopt.common.response.ApiResponse;
import org.sopt.party.code.SuccessCode;
import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.request.PartyJoinRequest;
import org.sopt.party.dto.response.InviteCodeResponse;
import org.sopt.party.dto.response.PartiesResponse;
import org.sopt.party.dto.response.PartyCreateResponse;
import org.sopt.party.dto.response.PartyJoinResponse;
import org.sopt.party.service.PartyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PartyController implements PartyControllerDocs {
    private final PartyService partyService;

    @Override
    public ResponseEntity<ApiResponse<PartyCreateResponse>> create(
        @AuthenticationPrincipal Long userId,
        @Valid @RequestBody PartyCreateRequest request
    ) {
        PartyCreateResponse response = partyService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(SuccessCode.PARTY_CREATED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<PartiesResponse>> getParties(@AuthenticationPrincipal Long userId){
        PartiesResponse response = partyService.getParties(userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.PARTIES_RETRIEVED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<PartyJoinResponse>> join(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PartyJoinRequest request
    ){
        PartyJoinResponse response = partyService.join(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(SuccessCode.PARTY_JOINED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<InviteCodeResponse>> getInviteCode(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long partyId
    ){
        InviteCodeResponse response = partyService.getInviteCode(userId, partyId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.INVITECODE_RETREIVED, response));
    }
}

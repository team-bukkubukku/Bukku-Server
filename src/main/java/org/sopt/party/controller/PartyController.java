package org.sopt.party.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.sopt.common.response.ApiResponse;
import org.sopt.party.code.SuccessCode;
import org.sopt.party.dto.request.InvitationRequest;
import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.request.PartyJoinRequest;
import org.sopt.party.dto.request.PartyNicknameRequest;
import org.sopt.party.dto.request.ProfileUpdateRequest;
import org.sopt.party.dto.response.*;
import org.sopt.party.service.PartyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PartyController implements PartyControllerDocs {
    private final PartyService partyService;

    @Override
    public ResponseEntity<ApiResponse<Void>> updateProfile(
        @AuthenticationPrincipal Long userId,
        @PathVariable Long partyId,
        @Valid @RequestBody ProfileUpdateRequest request
    ) {
        partyService.updateProfile(userId, partyId, request);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(ApiResponse.success(SuccessCode.PARTY_PROFILE_UPDATED));
    }

    @Override
    public ResponseEntity<ApiResponse<PartyCreateResponse>> create(
        @AuthenticationPrincipal Long userId,
        @RequestBody PartyCreateRequest request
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
    public ResponseEntity<ApiResponse<InvitationResponse>> getInvitation(
            @AuthenticationPrincipal Long userId,
            @ModelAttribute InvitationRequest request
    ){
        InvitationResponse response = partyService.getInvitation(userId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.PARTY_INVITATION_RETRIEVED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<PartyJoinResponse>> join(
            @AuthenticationPrincipal Long userId,
            @RequestBody PartyJoinRequest request
    ){
        PartyJoinResponse response = partyService.join(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(SuccessCode.PARTY_JOINED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<NicknameAvailabilityResponse>> checkNickname(
            @AuthenticationPrincipal Long userId,
            @ModelAttribute PartyNicknameRequest request
    ){
        NicknameAvailabilityResponse response = partyService.checkNickname(userId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.NICKNAME_AVAILABILITY_CHECKED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<InviteCodeResponse>> getInviteCode(
            @AuthenticationPrincipal Long userId,
            Long partyId
    ){
        InviteCodeResponse response = partyService.getInviteCode(userId, partyId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.INVITECODE_RETREIVED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<PartyMemberResponse>> getMembers(
            @AuthenticationPrincipal Long userId,
            Long partyId,
            int page,
            int size
    ){
        PartyMemberResponse response = partyService.getMembers(userId, partyId, page, size);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.PARTY_MEMBERS_RETRIEVED, response));
    }
    @Override
    public ResponseEntity<ApiResponse<Void>> deleteMember(
            @AuthenticationPrincipal Long userId,
            Long memberId
    ){
        partyService.deleteMember(userId, memberId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(SuccessCode.PARTY_MEMBER_LEFT));
    }
}

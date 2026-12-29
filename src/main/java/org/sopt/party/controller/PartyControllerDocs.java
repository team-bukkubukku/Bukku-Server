package org.sopt.party.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.sopt.common.response.ApiResponse;
import org.sopt.party.dto.request.InvitationRequest;
import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.request.PartyJoinRequest;
import org.sopt.party.dto.request.PartyNicknameRequest;
import org.sopt.party.dto.request.ProfileUpdateRequest;
import org.sopt.party.dto.response.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "파티", description = "파티 관련 API")
@RequestMapping("/api/v1/parties")
public interface PartyControllerDocs {

    @Operation(
        summary = "내 파티 프로필 수정",
        description = "세 필드를 모두 전달합니다. 변경하지 않는 항목은 기존 값을 전달합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "프로필 수정 성공",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(value = """
                {"status":200,"code":"PARTY_PROFILE_UPDATED","message":"파티 프로필이 성공적으로 수정되었습니다.","data":null}
                """))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "요청값 검증 실패"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파티 멤버 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "파티 내 닉네임 중복")
    })
    @PatchMapping("/{partyId}/profile")
    ResponseEntity<ApiResponse<Void>> updateProfile(
        @Parameter(hidden = true) Long userId,
        @PathVariable Long partyId,
        @Valid @RequestBody ProfileUpdateRequest request
    );

    @Operation(
        summary = "파티 생성",
        description = "로그인한 사용자가 파티와 프로필을 함께 생성합니다. "
            + "이후 생성된 파티 ID와 초대 코드를 반환합니다. 초대 코드는 숫자 8자리 문자열이며 만료되지 않습니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201",
        description = "파티 생성 성공",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = PartyCreatedBody.class),
            examples = @ExampleObject(name = "생성 성공", value = """
                {
                  "status": 201,
                  "code": "PARTY_CREATED",
                  "message": "파티가 성공적으로 생성되었습니다.",
                  "data": { "partyId": 1, "invitedCode": "12345678" }
                }
                """)
        )
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "요청 본문 형식 오류 또는 필수값·길이 검증 실패",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ErrorBody.class),
            examples = {
                @ExampleObject(name = "잘못된 JSON", value = """
                    {
                      "status": 400,
                      "code": "INVALID_REQUEST_BODY",
                      "message": "잘못된 요청 형식입니다.",
                      "data": null
                    }
                    """)
            }
        )
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "401",
        description = "로그인 필요",
        content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(name="사용자 인증", value = """
                        {
                          "status": 401,
                          "code": "UNAUTHORIZED",
                          "message": "인증되지 않은 사용자입니다.",
                          "data": null
                        }
                        
                        """)
        )
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "500",
        description = "서버 내부 오류",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ErrorBody.class),
            examples = @ExampleObject(name = "서버 오류", value = """
                {
                  "status": 500,
                  "code": "INTERNAL_SERVER_ERROR",
                  "message": "예상하지 못한 서버 에러",
                  "data": null
                }
                """)
        )
    )
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    ResponseEntity<ApiResponse<PartyCreateResponse>> create(
        @Parameter(hidden = true) Long userId,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "파티 이름은 1~20자입니다. "
                + "닉네임은 2~10자이며 두 이미지 키도 필수입니다.",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = PartyCreateRequest.class),
                examples = @ExampleObject(name = "파티 생성 요청", value = """
                    {
                      "partyName": "부꾸부꾸 서버팟",
                      "profile": {
                        "nickname": "이수",
                        "profileImageKey": "profiles/1.png",
                        "defaultCoordieImageKey": "characters/default_1.png"
                      }
                    }
                    """)
            )
        )
        @Valid @RequestBody PartyCreateRequest request
    );

    @Operation(
            summary = "파티 목록 조회",
            description = "사용자가 현재 참여 중인 파티 목록을 조회합니다. "
                    + "단, 참여하고 있는 파티가 없을 경우에는 빈 배열을 반환합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "파티 조회 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PartyCreatedBody.class),
                    examples = @ExampleObject(name = "조회 성공", value = """
                            {
                               "status": 200,
                               "code": "PARTIES_RETRIEVED",
                               "message": "파티 목록이 성공적으로 조회되었습니다.",
                               "data": {
                                 "parties": [
                                   {
                                     "partyId": 1,
                                     "partyName": "부꾸부꾸 서버팟",
                                     "me": {
                                       "userId": 1,
                                       "memberId": 1,
                                       "nickname": "이수",
                                       "profileImageKey": "example/1.png"
                                     },
                                     "members": [
                                       {
                                         "userId": 2,
                                         "memberId": 2,
                                         "profileImageKey": "example/2.png"
                                       }
                                     ]
                                   }
                                 ]
                               }
                             }
                """)
            )
    )
    @GetMapping()
    ResponseEntity<ApiResponse<PartiesResponse>> getParties(@Parameter(hidden = true) Long userId);

    @Operation(
            summary = "파티 초대장 확인",
            description = "사용자가 초대코드를 통해 참여하려는 파티 정보를 조회합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "파티 초대장 조회 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PartyCreatedBody.class),
                    examples = @ExampleObject(name = "조회 성공", value = """
                            {
                                      "status": 200,
                                      "code": "PARTY_INVITATION_RETRIEVED",
                                      "message": "파티 초대장을 조회했습니다.",
                                      "data": {
                                        "partyName": "부꾸부꾸 서버팟",
                                        "memberCount": 3,
                                        "alreadyJoined": false,
                                        "partyId": null,
                                        "members": [
                                          {
                                    	      "imageUrl": "https://cdn.example.com/characters/1.png"
                                          },
                                          {
                                    	      "imageUrl": "https://cdn.example.com/characters/2.png"
                                    	      },
                                          {
                                    	      "imageUrl": "https://cdn.example.com/characters/3.png"
                                    	      }
                                        ]
                                      }
                                    }
                    """)
            )
    )
    @GetMapping("/invitation")
    ResponseEntity<ApiResponse<InvitationResponse>> getInvitation(
            @Parameter(hidden = true) Long userId,
            @ModelAttribute InvitationRequest request
    );

    @Operation(
            summary = "파티 참여",
            description = "사용자가 초대코드를 통해 파티에 참여합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "파티 참여 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PartyCreatedBody.class),
                    examples = @ExampleObject(name = "참여 성공", value = """
                            {
                                "status": 201,
                                "code": "PARTY_JOINED",
                                "message": "파티에 참여하였습니다.",
                                "data": {
                                  "partyId": 1,
                                  "partyName": "부꾸부꾸 서퍼팟",
                                  "memberId": 2
                                }
                              }
                    """)
            )
    )
    @PostMapping("/join")
    ResponseEntity<ApiResponse<PartyJoinResponse>> join(
            @Parameter(hidden = true) Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "초대코드는 숫자 8자리입니다. "
                            + "닉네임은 2~10자이며 두 이미지 키도 필수입니다.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PartyJoinRequest.class),
                            examples = @ExampleObject(name = "파티 생성 요청", value = """
                                    {
                                      "inviteCode": "11117777",
                                      "profile": {
                                        "nickname": "이수",
                                        "profileImageKey": "profiles/1.png",
                                        "defaultCoordieImageKey": "characters/default_1.png"
                                      }
                                    }
                            """)
                    )
            )
            @Valid @RequestBody PartyJoinRequest request
    );
    @Operation(
            summary = "닉네임 중복 검사",
            description = "파티에서 사용 가능한 닉네임인지 여부를 검사합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "닉네임 검사 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "닉네임 검사 성공", value = """
                            {
                              "status": 200,
                              "code": "NICKNAME_AVAILABILITY_CHECKED",
                              "message": "닉네임 사용 가능 여부가 조회되었습니다.",
                              "data":{
                                  "available": false
                                }
                            }
                    """)
            )
    )
    @GetMapping("/nickname")
    ResponseEntity<ApiResponse<NicknameAvailabilityResponse>> checkNickname(
            @Parameter(hidden = true) Long userId,
            @Valid @ModelAttribute PartyNicknameRequest request
    );

    @Operation(
            summary = "파티 초대코드 조회",
            description = "사용자가 partyId를 통해 참여 중인 파티의 초대코드를 조회합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "파티 초대 코드 조회 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PartyCreatedBody.class),
                    examples = @ExampleObject(name = "조회 성공", value = """
                            {
                                "status": 200,
                                "code": "INVITECODE_RETREIVED",
                                "message": "해당 파티의 초대코드가 조회되었습니다.",
                                "data": {
                                    "inviteCode": "81149894"
                                }
                            }
                    """)
            )
    )
    @GetMapping("/{partyId}/code")
    ResponseEntity<ApiResponse<InviteCodeResponse>> getInviteCode(@Parameter(hidden = true) Long userId, @PathVariable Long partyId);

    @Operation(
            summary = "파티 홈 조회",
            description = "partyId를 통해 참여 중인 파티홈을 조회합니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "파티 홈 조회 성공",
            content = @Content(
                    examples = @ExampleObject(name = "조회 성공", value = """
                            {
                                        "status": 200,
                                        "code": "PARTY_MEMBERS_RETRIEVED",
                                        "message": "파티원 목록 조회에 성공하였습니다.",
                                        "data": {
                                            "partyId": 2011,
                                            "partyName": "서버팟",
                                            "memberCount": 3,
                                            "page": 0,
                                            "size": 4,
                                            "totalPages": 1,
                                            "hasNext": false,
                                            "members": [
                                                {
                                                    "memberId": 11,
                                                    "nickname": "이수",
                                                    "recentCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/images/coordie-2.png",
                                                    "defaultCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/characters/default_2.png",
                                                    "isMe": true
                                                },
                                                {
                                                    "memberId": 12,
                                                    "nickname": "승희",
                                                    "recentCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/images/coordie-2.png",
                                                    "defaultCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/characters/default_2.png",
                                                    "isMe": false
                                                },
                                                {
                                                    "memberId": 13,
                                                    "nickname": "현준",
                                                    "recentCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/images/coordie-2.png",
                                                    "defaultCoordieImageUrl": "https://bukku-s3-bucket.s3.ap-northeast-2.amazonaws.com/characters/default_2.png",
                                                    "isMe": false
                                                }
                                            ]
                                        }
                                    }
                    """)
            )
    )
    @GetMapping("/{partyId}/members")
    ResponseEntity<ApiResponse<PartyMemberResponse>> getMembers(
            @Parameter(hidden = true) Long userId,
            @PathVariable Long partyId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "4") @Min(1) @Max(4) int size
    );

    @Operation(
            summary = "파티 나가기",
            description = "사용자가 memberId 통해 참여 중인 파티에서 나갑니다."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "파티 나가기 성공",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "나가기 성공", value = """
                            {
                                "status": 200,
                                "code": "PARTY_MEMBER_LEFT",
                                "message": "해당 파티에서 성공적으로 나갔습니다.",
                                "data": null
                            }
                    """)
            )
    )
    @DeleteMapping("/members/{memberId}")
    ResponseEntity<ApiResponse<Void>> deleteMember(@Parameter(hidden = true) Long userId, @PathVariable Long memberId);

    @Schema(description = "파티 생성 성공 응답")
    record PartyCreatedBody(int status, String code, String message, PartyCreateResponse data) {}

    @Schema(description = "오류 응답")
    record ErrorBody(int status, String code, String message, Object data) {}
}

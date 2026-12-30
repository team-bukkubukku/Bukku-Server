package org.sopt.party.service;

import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.dressroom.repository.GuestbookRepository;
import org.sopt.party.dto.request.InvitationRequest;
import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.request.PartyJoinRequest;
import org.sopt.party.dto.request.PartyNicknameRequest;
import org.sopt.party.dto.request.ProfileUpdateRequest;
import org.sopt.party.dto.response.*;
import org.sopt.party.entity.Party;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.exception.*;
import org.sopt.party.generator.InviteCodeGenerator;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.entity.User;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartyService {
    private final PartyRepository partyRepository;
    private final InviteCodeGenerator inviteCodeGenerator;
    private final PartyMemberRepository partyMemberRepository;
    private final UserRepository userRepository;
    private final GuestbookRepository guestbookRepository;
    private final CoordieRepository coordieRepository;
    private final ImageStorageService imageStorageService;
    private final ImageDeletionService imageDeletionService;

    @Transactional
    public void updateProfile(Long userId, Long partyId, ProfileUpdateRequest request) {
        PartyMember member = partyMemberRepository.findByParty_IdAndUser_IdAndLeftAtIsNull(partyId, userId)
            .orElseThrow(PartyMemberNotFoundException::new);
        if (partyMemberRepository.existsByParty_IdAndNicknameAndIdNotAndLeftAtIsNull(
            partyId, request.nickname(), member.getId())) {
            throw new DuplicateNicknameException();
        }

        String previousProfile = member.getProfileImageKey();
        String previousCoordie = member.getDefaultCoordieImageKey();
        member.updateProfile(request.nickname(), request.profileImageKey(), request.defaultCoordieImageKey());

        Stream.of(previousProfile, previousCoordie)
            .filter(key -> key != null && !key.isBlank())
            .distinct()
            .filter(key -> !key.equals(request.profileImageKey()) && !key.equals(request.defaultCoordieImageKey()))
            .forEach(imageDeletionService::deleteImageAfterCommit);
    }

    @Transactional
    public PartyCreateResponse create(Long userId, PartyCreateRequest request) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
            .orElseThrow(UserNotFoundException::new);

        Party party = partyRepository.save(Party.builder()
            .name(request.partyName())
            .inviteCode(inviteCodeGenerator.generate())  // 코드 생성
            .build());

        partyMemberRepository.save(PartyMember.builder()
            .party(party)
            .user(user)
            .nickname(request.profile().nickname())
            .profileImageKey(request.profile().profileImageKey())
            .defaultCoordieImageKey(request.profile().defaultCoordieImageKey())
            .build());

        return new PartyCreateResponse(party.getId(), party.getInviteCode());
    }
    @Transactional(readOnly = true)
    public PartiesResponse getParties(Long userId) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        // 사용자가 참여 중인 party member 리스트 조회
        List<PartyMember> myParties = partyMemberRepository.findAllByUser_IdAndLeftAtIsNullOrderByCreatedAtDescIdDesc(userId);
        if(myParties.isEmpty()){
            return new PartiesResponse(List.of()); // 정보 없으면 빈 배열
        }
        // partyId 추출
        List<Long> partyIds = myParties.stream()
                .map(member -> member.getParty().getId())
                .distinct()
                .toList();
        // 파티 별 전체 멤버 조회
        Map<Long, List<PartyMember>> membersByParty = partyMemberRepository
                .findAllByParty_IdInAndUser_IdNotAndLeftAtIsNullOrderByCreatedAtDescIdDesc(partyIds, userId)  // 최신 참여 순 + 나 제외
                .stream()
                .collect(Collectors.groupingBy(m -> m.getParty().getId()));  // 파티별로 묶기
        List<PartiesResponse.PartyInfo> parties = myParties.stream()
                .map(mine -> toPartyInfo(mine, membersByParty.getOrDefault(mine.getParty().getId(), List.of())))
                .toList();
        return new PartiesResponse(parties);
    }
    private PartiesResponse.PartyInfo toPartyInfo(PartyMember mine, List<PartyMember> otherMembers) {
        Party party = mine.getParty();
        PartiesResponse.Me me = new PartiesResponse.Me(
                mine.getUser().getId(),
                mine.getId(),
                mine.getNickname(),
                imageStorageService.getImageUrl(mine.getProfileImageKey())
        );
        List<PartiesResponse.MemberInfo> others = otherMembers.stream()
                .map(m -> new PartiesResponse.MemberInfo(
                        m.getUser().getId(),
                        m.getId(),
                        imageStorageService.getImageUrl(m.getProfileImageKey())))
                .toList();
        return new PartiesResponse.PartyInfo(party.getId(), party.getName(), me, others);
    }
    @Transactional(readOnly = true)
    public InvitationResponse getInvitation(Long userId, InvitationRequest request) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        Party party = partyRepository.findByInviteCode(request.inviteCode())
                .orElseThrow(PartyNotFound::new);
        boolean alreadyJoined = partyMemberRepository.existsByUser_IdAndParty_IdAndLeftAtIsNull(userId, party.getId());
        // 파티 멤버 정보 조회 -> 옷(가장 최신코디)
        List<InvitationResponse.MemberImage> members = partyMemberRepository
                .findInvitationMembers(  // 일단 파티 참여순
                        party.getId(),
                        userId,
                        PageRequest.of(0, 4)
                )
                .stream()
                .map(member -> new InvitationResponse.MemberImage(
                        getCoordieImageUrl(member, userId)
                ))
                .toList();

        long memberCount = partyMemberRepository.countByParty_IdAndLeftAtIsNull(party.getId());
        return new InvitationResponse(
                party.getName(),
                Math.toIntExact(memberCount),
                alreadyJoined,
                alreadyJoined ? party.getId() : null,
                members
        );
    }
    @Transactional
    public PartyJoinResponse join(Long userId, PartyJoinRequest request) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(UserNotFoundException::new);
        // 초대 코드로 파티 찾기
        Party party = partyRepository.findByInviteCode(request.inviteCode())
                .orElseThrow(PartyNotFound::new);
        // 파티는 중복 참여 안됨
        if(partyMemberRepository.existsByUser_IdAndParty_IdAndLeftAtIsNull(userId, party.getId())){
            throw new AlreadyInPartyException();
        }
        // 닉네임 중복 확인
        if(partyMemberRepository.existsByParty_IdAndNicknameAndLeftAtIsNull(party.getId(), request.profile().nickname())){
            throw new DuplicateNicknameException();
        }
        PartyMember member = partyMemberRepository.save(PartyMember.builder()
                .party(party)
                .user(user)
                .nickname(request.profile().nickname())
                .profileImageKey(request.profile().profileImageKey())
                .defaultCoordieImageKey(request.profile().defaultCoordieImageKey())
                .build());
        return new PartyJoinResponse(party.getId(),party.getName(), member.getId());
    }
    @Transactional(readOnly = true)
    public NicknameAvailabilityResponse checkNickname(Long userId, PartyNicknameRequest request) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        Party party = partyRepository.findByInviteCode(request.inviteCode())
                .orElseThrow(PartyNotFound::new);
        boolean avaliable = !partyMemberRepository.existsByParty_IdAndNicknameAndLeftAtIsNull(party.getId(), request.nickname());
        return new NicknameAvailabilityResponse(avaliable);
    }

    @Transactional(readOnly = true)
    public InviteCodeResponse getInviteCode(Long userId, Long partyId) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        PartyMember member = partyMemberRepository.findByParty_IdAndUser_IdAndLeftAtIsNull(partyId, userId)
                .orElseThrow(PartyMemberNotFoundException::new);
        return new InviteCodeResponse(member.getParty().getInviteCode());

    }
    @Transactional(readOnly = true)
    public PartyMemberResponse getMembers(Long userId, Long partyId, int page, int size) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        PartyMember me = partyMemberRepository.findByParty_IdAndUser_IdAndLeftAtIsNull(partyId,userId)
                .orElseThrow(PartyMemberNotFoundException::new);
        Page<PartyMember> result = partyMemberRepository.findVisibleMembers(partyId, userId, PageRequest.of(page, size));

        List<PartyMemberResponse.MemberDetail> members = result.getContent().stream()
                .map(m -> new PartyMemberResponse.MemberDetail(
                        m.getId(),
                        m.getNickname(),
                        getCoordieImageUrl(m, userId),
                        imageStorageService.getImageUrl(m.getDefaultCoordieImageKey()),
                        m.getId().equals(me.getId())))
                .toList();
        return new PartyMemberResponse(
                partyId,
                me.getParty().getName(),
                partyMemberRepository.countByParty_IdAndLeftAtIsNull(partyId),   // 차단자 수 포함
                result.getNumber(),
                result.getSize(),
                result.getTotalPages(),
                result.hasNext(),
                members
        );
    }
    private String getCoordieImageUrl(PartyMember member, Long userId) {
        String imageKey = coordieRepository
                .findLatestVisibleImageKeys(member.getId(), userId, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElse(member.getDefaultCoordieImageKey());
        return imageStorageService.getImageUrl(imageKey);
    }
    @Transactional
    public void deleteMember(Long userId, Long memberId) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        // 파티 멤버 존재하는지 확인
        PartyMember member = partyMemberRepository.findById(memberId)
                .orElseThrow(PartyMemberNotFoundException::new);
        if(!member.getUser().getId().equals(userId)){  // 나가려는 대상이 본인인지
            throw new PartyMemberNotFoundException();
        }
        if (member.getLeftAt() != null) {  // 이미 나간 파티
            throw new AlreadyLeftPartyException();
        }
        // 받은 코디 + 방명록 삭제
        coordieRepository.deleteByTargetUserId(memberId);
        guestbookRepository.deleteByTargetId(memberId);
        member.leave(LocalDateTime.now());
    }
}

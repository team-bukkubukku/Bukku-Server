package org.sopt.party.service;

import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.request.PartyJoinRequest;
import org.sopt.party.dto.response.InviteCodeResponse;
import org.sopt.party.dto.response.PartiesResponse;
import org.sopt.party.dto.response.PartyCreateResponse;
import org.sopt.party.dto.response.PartyJoinResponse;
import org.sopt.party.entity.Party;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.exception.AlreadyInPartyException;
import org.sopt.party.exception.PartyMemberNotFoundException;
import org.sopt.party.exception.PartyNotFound;
import org.sopt.party.generator.InviteCodeGenerator;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.entity.User;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartyService {
    private final PartyRepository partyRepository;
    private final InviteCodeGenerator inviteCodeGenerator;
    private final PartyMemberRepository partyMemberRepository;
    private final UserRepository userRepository;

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
                mine.getProfileImageKey()
        );
        List<PartiesResponse.MemberInfo> others = otherMembers.stream()
                .map(m -> new PartiesResponse.MemberInfo(m.getUser().getId(), m.getId(), m.getProfileImageKey()))
                .toList();
        return new PartiesResponse.PartyInfo(party.getId(), party.getName(), me, others);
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
    public InviteCodeResponse getInviteCode(Long userId, Long partyId) {
        if(!userRepository.existsByIdAndDeletedAtIsNull(userId)){throw new UserNotFoundException();}
        PartyMember member = partyMemberRepository.findByParty_IdAndUser_IdAndLeftAtIsNull(partyId, userId)
                .orElseThrow(PartyMemberNotFoundException::new);
        return new InviteCodeResponse(member.getParty().getInviteCode());

    }
}

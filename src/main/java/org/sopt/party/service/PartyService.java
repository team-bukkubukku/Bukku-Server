package org.sopt.party.service;

import org.sopt.party.dto.request.PartyCreateRequest;
import org.sopt.party.dto.response.PartyCreateResponse;
import org.sopt.party.entity.Party;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.generator.InviteCodeGenerator;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.entity.User;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartyService {
    private final PartyRepository partyRepository;
    private final InviteCodeGenerator inviteCodeGenerator;
    private final PartyMemberRepository partyMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public PartyCreateResponse create(Long userId, PartyCreateRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(UserNotFoundException::new);

        Party party = partyRepository.save(Party.builder()
            .name(request.partyName())
            .inviteCode(inviteCodeGenerator.generate())  // 코드 생성
            .build());

        partyMemberRepository.save(PartyMember.builder()
            .party(party)
            .user(user)
            .nickname(request.nickname())
            .profileImageKey(request.profileImageKey())
            .defaultCoordieImageKey(request.defaultCoordieImageKey())
            .build());

        return new PartyCreateResponse(party.getId(), party.getInviteCode());
    }

}

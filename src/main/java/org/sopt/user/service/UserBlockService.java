package org.sopt.user.service;

import lombok.RequiredArgsConstructor;

import org.sopt.party.entity.PartyMember;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.dto.response.BlockedUsersResponse;
import org.sopt.party.exception.PartyMemberNotFoundException;
import org.sopt.user.dto.response.UserBlockResponse;
import org.sopt.user.entity.Block;
import org.sopt.user.entity.User;
import org.sopt.user.exception.AlreadyBlockException;
import org.sopt.user.exception.BlockNotFound;
import org.sopt.user.exception.SelfBlockException;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.BlockRepository;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserBlockService {
    private final UserRepository userRepository;
    private final BlockRepository blockRepository;
	private final PartyMemberRepository partyMemberRepository;

    @Transactional
    public UserBlockResponse block(Long userId, Long blockedMemberId) {
        User blocker = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(UserNotFoundException::new);
        PartyMember blockedMember = partyMemberRepository.findById(blockedMemberId)
                .orElseThrow(PartyMemberNotFoundException::new);
        Long blockedUserId = blockedMember.getUser().getId();
        // 본인이 속한 파티의 멤버만 차단 가능
        if (!partyMemberRepository.existsByUser_IdAndParty_IdAndLeftAtIsNull(userId, blockedMember.getParty().getId())) {
            throw new PartyMemberNotFoundException();
        }
        User blocked = blockedMember.getUser();
        // 본인 차단 방지
        if(Objects.equals(userId, blockedUserId)){
            throw new SelfBlockException();
        };
        // 중복 차단 방지
        if(blockRepository.findByBlockerIdAndBlockedId(userId, blocked.getId()).isPresent()) {
            throw new AlreadyBlockException();
        }
        String partyName = blockedMember.getParty().getName();

        Block block = Block.builder()
                .blocker(blocker)
                .blocked(blocked)
                .blockedNickname(blockedMember.getNickname())
                .blockedPartyName(partyName)
                .build();
        blockRepository.save(block);
        return new UserBlockResponse(blockedUserId, partyName, blockedMember.getNickname());
    }

    @Transactional
    public void unblock(Long userId, Long blockedUserId) {
        Block block = blockRepository.findByBlockerIdAndBlockedId(userId, blockedUserId)
                .orElseThrow(BlockNotFound::new);
        blockRepository.delete(block);
    }

    @Transactional(readOnly = true)
    public BlockedUsersResponse getBlockedUsers(Long userId) {
        if (!userRepository.existsByIdAndDeletedAtIsNull(userId)) {
            throw new UserNotFoundException();
        }

        List<BlockedUsersResponse.BlockedUserInfo> blockedUsers =
                blockRepository.findAllByBlockerIdOrderByCreatedAtDescIdDesc(userId)
                        .stream()
                        .map(block -> new BlockedUsersResponse.BlockedUserInfo(
                                block.getBlocked().getId(),
                                block.getBlockedPartyName(),
                                block.getBlockedNickname()
                        ))
                        .toList();

        return new BlockedUsersResponse(blockedUsers);
    }
}

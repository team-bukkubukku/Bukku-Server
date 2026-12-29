package org.sopt.user.service;

import lombok.RequiredArgsConstructor;

import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.dto.response.BlockedUsersResponse;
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
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserBlockService {
    private final UserRepository userRepository;
    private final BlockRepository blockRepository;
    private final PartyMemberRepository partyMemberRepository;
    private final ImageStorageService imageStorageService;

    // 사용자 차단
    @Transactional
    public UserBlockResponse block(Long userId, Long blockedeUserId){
        // 차단하러는 게 본인인지
        if(Objects.equals(userId, blockedeUserId)) {
            throw new SelfBlockException();
        };
        User blocker = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        User blocked = userRepository.findById(blockedeUserId)
                .orElseThrow(UserNotFoundException::new);
        // 이미 차단했는지
        if(blockRepository.findByBlockerIdAndBlockedId(userId, blockedeUserId).isPresent()) {
            throw new AlreadyBlockException();
        }

        Block block = Block.builder()
                .blocker(blocker)
                .blocked(blocked)
                .build();
        blockRepository.save(block);
        return new UserBlockResponse(blockedeUserId);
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

        List<Block> blocks = blockRepository.findAllByBlockerIdOrderByCreatedAtDescIdDesc(userId);
        if (blocks.isEmpty()) {
            return new BlockedUsersResponse(List.of());
        }

        List<Long> blockedUserIds = blocks.stream()
                .map(block -> block.getBlocked().getId())
                .toList();

        Map<Long, PartyMember> profiles = partyMemberRepository
                .findSharedActiveProfiles(userId, blockedUserIds)
                .stream()
                .collect(Collectors.toMap(member -> member.getUser().getId(), Function.identity(),
                        (newest, ignored) -> newest));

        List<BlockedUsersResponse.BlockedUserInfo> blockedUsers = blockedUserIds.stream()
                .map(blockedUserId -> toBlockedUserInfo(blockedUserId, profiles.get(blockedUserId)))
                .toList();
        return new BlockedUsersResponse(blockedUsers);
    }

    private BlockedUsersResponse.BlockedUserInfo toBlockedUserInfo(Long userId, PartyMember profile) {
        if (profile == null) {
            return new BlockedUsersResponse.BlockedUserInfo(userId, null, null);
        }
        String imageKey = profile.getProfileImageKey();
        return new BlockedUsersResponse.BlockedUserInfo(userId, profile.getNickname(),
                imageKey == null ? null : imageStorageService.getImageUrl(imageKey));
    }
}

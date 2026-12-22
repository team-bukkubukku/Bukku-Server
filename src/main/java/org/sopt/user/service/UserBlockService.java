package org.sopt.user.service;

import lombok.RequiredArgsConstructor;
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
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserBlockService {
    private final UserRepository userRepository;
    private final BlockRepository blockRepository;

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
        if(blockRepository.findByBlockerIdAndBlockedId(userId, blockedeUserId) != null){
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
        Block block = blockRepository.findByBlockerIdAndBlockedId(userId, blockedUserId);
        if (block == null) {
            throw new BlockNotFound();
        }
        blockRepository.delete(block);
    }
}

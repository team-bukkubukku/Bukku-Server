package org.sopt.user.service;

import org.sopt.user.repository.BlockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BlockService {
	private final BlockRepository blockRepository;

	@Transactional(readOnly = true)
	public boolean isBlockedBetween(Long userId, Long otherUserId) {
		return blockRepository.findByBlockerIdAndBlockedId(userId, otherUserId).isPresent()
			|| blockRepository.findByBlockerIdAndBlockedId(otherUserId, userId).isPresent();
	}
}

package org.sopt.user.repository;

import org.sopt.user.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockRepository extends JpaRepository<Block, Long> {
	long deleteByBlocker_IdOrBlocked_Id(Long blockerId, Long blockedId);
}

package org.sopt.user.repository;

import org.sopt.user.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface BlockRepository extends JpaRepository<Block, Long>, JpaSpecificationExecutor<Block> {
     Optional<Block> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);
public interface BlockRepository extends JpaRepository<Block, Long> {
	long deleteByBlocker_IdOrBlocked_Id(Long blockerId, Long blockedId);
}

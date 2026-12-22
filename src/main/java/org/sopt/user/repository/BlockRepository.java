package org.sopt.user.repository;

import org.sopt.user.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BlockRepository extends JpaRepository<Block, Long>, JpaSpecificationExecutor<Block> {
     Block findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

}

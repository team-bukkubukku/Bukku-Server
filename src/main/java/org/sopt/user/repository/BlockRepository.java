package org.sopt.user.repository;

import org.sopt.user.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface BlockRepository extends JpaRepository<Block, Long>, JpaSpecificationExecutor<Block> {
    Optional<Block> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    void deleteByBlocker_IdOrBlocked_Id(Long blockerId, Long blockedId);

    List<Block> findAllByBlockerIdOrderByCreatedAtDescIdDesc(Long blockerId);
}

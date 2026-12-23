package org.sopt.dressroom.repository;

import java.util.List;

import org.sopt.dressroom.entity.Coordie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CoordieRepository extends JpaRepository<Coordie, Long> {
	@Query("select c.id from Coordie c where c.targetUser.id = :partyMemberId")
	List<Long> findIdsByTargetUserId(Long partyMemberId);

	@Query("select c.imageKey from Coordie c where c.targetUser.id = :partyMemberId")
	List<String> findImageKeysByTargetUserId(Long partyMemberId);

	void deleteByTargetUserId(Long partyMemberId);
}

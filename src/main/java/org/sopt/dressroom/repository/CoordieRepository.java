package org.sopt.dressroom.repository;

import java.util.List;

import org.sopt.dressroom.entity.Coordie;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CoordieRepository extends JpaRepository<Coordie, Long> {
	@Query("""
		select c from Coordie c
		join fetch c.creator creator
		where c.targetUser.id = :partyMemberId
		and not exists (
			select 1 from Block b
			where (b.blocker.id = :userId and b.blocked.id = creator.user.id)
			or (b.blocker.id = creator.user.id and b.blocked.id = :userId)
		)
		order by c.id desc
		""")
	List<Coordie> findAllVisibleByTargetUserId(Long partyMemberId, Long userId);

	@Query("select c.id from Coordie c where c.targetUser.id = :partyMemberId")
	List<Long> findIdsByTargetUserId(Long partyMemberId);

	@Query("select c.imageKey from Coordie c where c.targetUser.id = :partyMemberId")
	List<String> findImageKeysByTargetUserId(Long partyMemberId);

	void deleteByTargetUserId(Long partyMemberId);

    @Query("""
    select c.imageKey from Coordie c
    where c.targetUser.id = :partyMemberId
    and not exists (
        select 1 from Block b
        where (b.blocker.id = :userId and b.blocked.id = c.creator.user.id)
           or (b.blocked.id = :userId and b.blocker.id = c.creator.user.id)
    )
    order by c.createdAt desc, c.id desc
    """)
    List<String> findLatestVisibleImageKeys(
            @Param("partyMemberId") Long partyMemberId,
            @Param("userId") Long userId,
            Pageable pageable
    );
}

package org.sopt.dressroom.repository;

import java.util.List;

import org.sopt.dressroom.entity.Guestbook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GuestbookRepository extends JpaRepository<Guestbook, Long> {
	@Query("""
		select g from Guestbook g
		join fetch g.author author
		where g.target.id = :partyMemberId
		and not exists (
			select 1 from Block b
			where (b.blocker.id = :userId and b.blocked.id = author.user.id)
			or (b.blocker.id = author.user.id and b.blocked.id = :userId)
		)
		order by g.id desc
		""")
	List<Guestbook> findAllVisibleByTargetId(Long partyMemberId, Long userId);

	@Query("select g.id from Guestbook g where g.target.id = :partyMemberId")
	List<Long> findIdsByTargetId(Long partyMemberId);

	void deleteByTargetId(Long partyMemberId);
}

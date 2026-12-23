package org.sopt.dressroom.repository;

import java.util.List;

import org.sopt.dressroom.entity.Guestbook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GuestbookRepository extends JpaRepository<Guestbook, Long> {
	@Query("select g.id from Guestbook g where g.target.id = :partyMemberId")
	List<Long> findIdsByTargetId(Long partyMemberId);

	void deleteByTargetId(Long partyMemberId);
}

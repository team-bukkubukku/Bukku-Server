package org.sopt.party.repository;

import java.util.List;
import java.util.Optional;

import org.sopt.party.entity.PartyMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartyMemberRepository extends JpaRepository<PartyMember, Long> {
	Optional<PartyMember> findByPartyIdAndUserIdAndLeftAtIsNull(Long partyId, Long userId);

	List<PartyMember> findAllByUserIdAndLeftAtIsNull(Long userId);

	List<PartyMember> findAllByUserId(Long userId);
}

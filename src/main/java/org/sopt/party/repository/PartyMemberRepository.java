package org.sopt.party.repository;

import java.util.List;
import java.util.Optional;

import org.sopt.party.entity.PartyMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PartyMemberRepository extends JpaRepository<PartyMember, Long> {
    @EntityGraph(attributePaths = "party")
    List<PartyMember> findAllByUser_IdAndLeftAtIsNullOrderByCreatedAtDescIdDesc(Long userId);
    List<PartyMember> findAllByParty_IdInAndUser_IdNotAndLeftAtIsNullOrderByCreatedAtDescIdDesc(List<Long> partyIds, Long userId);
    boolean existsByUser_IdAndParty_IdAndLeftAtIsNull(Long userId, Long partyId);
    boolean existsByParty_IdAndUser_IdAndLeftAtIsNull(Long partyId, Long userId);
    Optional<PartyMember> findByIdAndLeftAtIsNull(Long memberId);

	  Optional<PartyMember> findByPartyIdAndUserIdAndLeftAtIsNull(Long partyId, Long userId);
	  List<PartyMember> findAllByUserIdAndLeftAtIsNull(Long userId);
	  List<PartyMember> findAllByUserId(Long userId);
}

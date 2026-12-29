package org.sopt.party.repository;

import java.util.List;
import java.util.Optional;

import org.sopt.party.entity.PartyMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PartyMemberRepository extends JpaRepository<PartyMember, Long> {
    @EntityGraph(attributePaths = "party")
    List<PartyMember> findAllByUser_IdAndLeftAtIsNullOrderByCreatedAtDescIdDesc(Long userId);
    @Query("""
        select member from PartyMember member
        where member.user.id in :userIds and member.leftAt is null
          and exists (
              select 1 from PartyMember mine
              where mine.party = member.party and mine.user.id = :blockerId and mine.leftAt is null
          )
        order by member.party.createdAt desc, member.party.id desc, member.id desc
        """)
    List<PartyMember> findSharedActiveProfiles(
        @Param("blockerId") Long blockerId, @Param("userIds") List<Long> userIds);
    List<PartyMember> findAllByParty_IdInAndUser_IdNotAndLeftAtIsNullOrderByCreatedAtDescIdDesc(List<Long> partyIds, Long userId);
    boolean existsByUser_IdAndParty_IdAndLeftAtIsNull(Long userId, Long partyId);
	boolean existsByParty_IdAndUser_IdAndLeftAtIsNull(Long partyId, Long userId);

	  Optional<PartyMember> findByPartyIdAndUserIdAndLeftAtIsNull(Long partyId, Long userId);
	  List<PartyMember> findAllByUserIdAndLeftAtIsNull(Long userId);
	  List<PartyMember> findAllByUserId(Long userId);
}

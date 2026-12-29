package org.sopt.party.repository;

import java.util.List;
import java.util.Optional;

import org.sopt.party.entity.PartyMember;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

public interface PartyMemberRepository extends JpaRepository<PartyMember, Long> {
    @EntityGraph(attributePaths = "party")
    List<PartyMember> findAllByUser_IdAndLeftAtIsNullOrderByCreatedAtDescIdDesc(Long userId);

    List<PartyMember> findAllByParty_IdInAndUser_IdNotAndLeftAtIsNullOrderByCreatedAtDescIdDesc(List<Long> partyIds, Long userId);
    boolean existsByParty_IdAndNicknameAndIdNotAndLeftAtIsNull(Long partyId, String nickname, Long memberId);

    boolean existsByParty_IdAndNicknameAndLeftAtIsNull(Long partyId, String nickname);

    boolean existsByUser_IdAndParty_IdAndLeftAtIsNull(Long userId, Long partyId);

    boolean existsByParty_IdAndUser_IdAndLeftAtIsNull(Long partyId, Long userId);

    Optional<PartyMember> findByIdAndLeftAtIsNull(Long memberId);

    Optional<PartyMember> findByPartyIdAndUserIdAndLeftAtIsNull(Long partyId, Long userId);

    List<PartyMember> findAllByUserIdAndLeftAtIsNull(Long userId);

    List<PartyMember> findAllByUserId(Long userId);

    @EntityGraph(attributePaths = "party")   // party까지 한 번에 조회
    Optional<PartyMember> findByParty_IdAndUser_IdAndLeftAtIsNull(Long partyId, Long userId);

    @Query(value = """
    select pm from PartyMember pm
    where pm.party.id = :partyId
      and pm.leftAt is null
      and not exists (select b.id from Block b
                      where b.blocker.id = :userId and b.blocked.id = pm.user.id)
    order by case when pm.user.id = :userId then 0 else 1 end, pm.createdAt, pm.id
    """,
            countQuery = """
    select count(pm) from PartyMember pm
    where pm.party.id = :partyId
      and pm.leftAt is null
      and not exists (select b.id from Block b
                      where b.blocker.id = :userId and b.blocked.id = pm.user.id)
    """)
	Page<PartyMember> findVisibleMembers(Long partyId, Long userId, Pageable pageable);

    long countByParty_IdAndLeftAtIsNull(Long partyId);
    @Query("""
    select pm from PartyMember pm
    where pm.party.id = :partyId
      and pm.leftAt is null
      and not exists (
          select b.id from Block b
          where b.blocker.id = :userId
            and b.blocked.id = pm.user.id
      )
    order by pm.createdAt asc, pm.id asc
    """)
    List<PartyMember> findInvitationMembers(
            @Param("partyId") Long partyId,
            @Param("userId") Long userId,
            Pageable pageable
    );
}

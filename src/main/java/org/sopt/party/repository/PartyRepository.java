package org.sopt.party.repository;

import org.sopt.party.entity.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PartyRepository extends JpaRepository<Party, Long> {
    boolean existsByInviteCode(String inviteCode);
    Optional<Party> findByInviteCode(String inviteCode);
}

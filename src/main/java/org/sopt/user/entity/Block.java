package org.sopt.user.entity;

import jakarta.persistence.*;
import org.sopt.common.entity.BaseEntity;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "blocks",
	uniqueConstraints = @UniqueConstraint(name = "uk_blocks_blocker_blocked", columnNames = {"blocker_id", "blocked_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Block extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "blocker_id", nullable = false)
	private User blocker;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "blocked_id", nullable = false)
	private User blocked;

    @Column(name = "blocked_nickname", nullable = false, length = 10)
    private String blockedNickname;

    @Column(name = "blocked_party_name", nullable = false, length = 20)
    private String blockedPartyName;

	@Builder
	public Block(User blocker, User blocked, String blockedNickname, String blockedPartyName) {
		this.blocker = blocker;
		this.blocked = blocked;
        this.blockedNickname = blockedNickname;
        this.blockedPartyName = blockedPartyName;
    }
}

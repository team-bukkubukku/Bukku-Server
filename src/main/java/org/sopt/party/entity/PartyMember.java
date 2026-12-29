package org.sopt.party.entity;

import java.time.LocalDateTime;

import org.sopt.common.entity.BaseEntity;
import org.sopt.user.entity.User;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "party_members")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartyMember extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "party_id", nullable = false)
	private Party party;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(length = 30)
	private String nickname;

	@Column(name = "profile_image_key", length = 512)
	private String profileImageKey;

	@Column(name = "default_coordie_image_key", length = 512)
	private String defaultCoordieImageKey;

	@Column(name = "left_at")
	private LocalDateTime leftAt;

	@LastModifiedDate
	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@Builder
	public PartyMember(Party party, User user, String nickname, String profileImageKey, String defaultCoordieImageKey) {
		this.party = party;
		this.user = user;
		this.nickname = nickname;
		this.profileImageKey = profileImageKey;
		this.defaultCoordieImageKey = defaultCoordieImageKey;
	}

	public void updateProfile(String nickname, String profileImageKey, String defaultCoordieImageKey) {
		this.nickname = nickname;
		this.profileImageKey = profileImageKey;
		this.defaultCoordieImageKey = defaultCoordieImageKey;
	}

	public void leave(LocalDateTime leftAt) {
		if (this.leftAt != null) {
			return;
		}
		this.leftAt = leftAt;
		clearProfileImages();
	}

	public void clearProfile() {
		this.nickname = null;
		clearProfileImages();
	}

	private void clearProfileImages() {
		this.profileImageKey = null;
		this.defaultCoordieImageKey = null;
	}
}

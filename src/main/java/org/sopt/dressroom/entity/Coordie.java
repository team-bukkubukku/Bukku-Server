package org.sopt.dressroom.entity;

import org.sopt.common.entity.BaseEntity;
import org.sopt.party.entity.PartyMember;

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
@Table(name = "coordies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coordie extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "creator_id", nullable = false)
	private PartyMember creator;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "target_user_id", nullable = false)
	private PartyMember targetUser;

	@Column(nullable = false, length = 20)
	private String title;

	@Column(name = "image_key", nullable = false, length = 512)
	private String imageKey;

	@Builder
	public Coordie(PartyMember creator, PartyMember targetUser, String title, String imageKey) {
		this.creator = creator;
		this.targetUser = targetUser;
		this.title = title;
		this.imageKey = imageKey;
	}
}

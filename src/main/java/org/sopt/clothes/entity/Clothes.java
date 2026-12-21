package org.sopt.clothes.entity;

import org.sopt.common.entity.BaseEntity;
import org.sopt.party.entity.Party;
import org.sopt.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clothes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Clothes extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "party_id", nullable = false)
	private Party party;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(nullable = false, length = 20)
	private String name;

	@Column(length = 512, nullable = false)
	private String imageKey;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ClothesCategory category;

	@Builder
	public Clothes(Party party, User user, String name, String imageKey, ClothesCategory category) {
		this.party = party;
		this.user = user;
		this.name = name;
		this.imageKey = imageKey;
		this.category = category;
	}
}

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
@Table(name = "guestbooks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Guestbook extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private PartyMember author;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "target_id", nullable = false)
	private PartyMember target;

	@Column(nullable = false, length = 60)
	private String content;

	@Builder
	public Guestbook(PartyMember author, PartyMember target, String content) {
		this.author = author;
		this.target = target;
		this.content = content;
	}

	public void updateContent(String content) {
		this.content = content;
	}
}

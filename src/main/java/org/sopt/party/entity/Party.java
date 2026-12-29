package org.sopt.party.entity;

import org.sopt.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parties")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Party extends BaseEntity {

	@Column(nullable = false, length = 20)
	private String name;

	@Column(name = "invite_code", nullable = false, unique = true, length = 8)
	private String inviteCode;

	@Builder
	public Party(String name, String inviteCode) {
		this.name = name;
		this.inviteCode = inviteCode;
	}
}

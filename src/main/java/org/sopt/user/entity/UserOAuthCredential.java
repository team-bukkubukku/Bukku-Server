package org.sopt.user.entity;

import java.time.LocalDateTime;

import org.sopt.common.entity.BaseEntity;
import org.sopt.user.converter.RefreshTokenAttributeConverter;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserOAuthCredential extends BaseEntity {

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false)
	private User user;

	@Convert(converter = RefreshTokenAttributeConverter.class)
	@Column(name = "refresh_token", nullable = false, length = 512)
	private String refreshToken;

	@LastModifiedDate
	@Column(nullable = false)
	private LocalDateTime updatedAt;
}

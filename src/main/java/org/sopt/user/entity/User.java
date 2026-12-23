package org.sopt.user.entity;

import java.time.LocalDateTime;

import org.sopt.auth.type.OAuthProvider;
import org.sopt.common.entity.BaseEntity;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(
	name = "uk_users_oauth_provider_id", columnNames = {"oauth_provider", "oauth_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@ColumnDefault("'ROLE_USER'")
	private UserRole role;

	@Column(name = "oauth_id", length = 255)
	private String oauthId;

	@Enumerated(EnumType.STRING)
	@Column(name = "oauth_provider", length = 20)
	private OAuthProvider oauthProvider;

	@Column(length = 255)
	private String email;

	@Column(name = "terms_agreed_at")
	private LocalDateTime termsAgreedAt;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	@LastModifiedDate
	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@Builder
	public User(UserRole role, String oauthId, OAuthProvider oauthProvider, String email,
		LocalDateTime termsAgreedAt) {
		this.role = role == null ? UserRole.ROLE_USER : role;
		this.oauthId = oauthId;
		this.oauthProvider = oauthProvider;
		this.email = email;
		this.termsAgreedAt = termsAgreedAt;
	}

	public void withdraw(LocalDateTime deletedAt) {
		this.deletedAt = deletedAt;
		this.oauthId = null;
		this.oauthProvider = null;
		this.email = null;
		this.termsAgreedAt = null;
	}
}

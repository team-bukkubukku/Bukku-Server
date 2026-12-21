package org.sopt.user.entity;

import java.time.LocalDateTime;

import org.sopt.auth.type.OAuthProvider;
import org.sopt.common.entity.BaseEntity;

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
	private UserRole role;

	@Column(name = "oauth_id")
	private String oauthId;

	@Enumerated(EnumType.STRING)
	@Column(name = "oauth_provider")
	private OAuthProvider oauthProvider;

	private String email;

	@Column(name = "terms_agreed_at")
	private LocalDateTime termsAgreedAt;

	@Builder
	public User(UserRole role, String oauthId, OAuthProvider oauthProvider, String email,
		LocalDateTime termsAgreedAt) {
		this.role = role;
		this.oauthId = oauthId;
		this.oauthProvider = oauthProvider;
		this.email = email;
		this.termsAgreedAt = termsAgreedAt;
	}
}

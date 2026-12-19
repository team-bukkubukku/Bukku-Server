package org.sopt.user.repository;

import java.util.Optional;

import org.sopt.user.entity.UserOAuthCredential;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOAuthCredentialRepository extends JpaRepository<UserOAuthCredential, Long> {

	Optional<UserOAuthCredential> findByUserId(Long userId);

	boolean existsByUserId(Long userId);

	void deleteByUserId(Long userId);
}

package org.sopt.user.repository;

import java.util.Optional;

import org.sopt.auth.type.OAuthProvider;
import org.sopt.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

	Optional<User> findByOauthIdAndOauthProviderAndDeletedAtIsNull(String oauthId, OAuthProvider oauthProvider);

	Optional<User> findByIdAndDeletedAtIsNull(Long userId);

	boolean existsByIdAndDeletedAtIsNull(Long userId);
}

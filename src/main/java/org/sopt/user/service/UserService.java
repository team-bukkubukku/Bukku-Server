package org.sopt.user.service;

import java.time.LocalDateTime;

import org.sopt.auth.oidc.AppleOAuthRefreshTokenExchanger;
import org.sopt.auth.oidc.AppleOAuthRevoker;
import org.sopt.auth.type.OAuthProvider;
import org.sopt.user.dto.response.UserAccountResponse;
import org.sopt.user.entity.UserOAuthCredential;
import org.sopt.user.exception.AuthorizationCodeRequiredException;
import org.sopt.user.dto.response.TokenClaimsResult;
import org.sopt.user.entity.User;
import org.sopt.user.entity.UserRole;
import org.sopt.common.exception.BaseException;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.UserOAuthCredentialRepository;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private static final int MAX_SEARCH_LIMIT = 50;

	private final UserRepository userRepository;
	private final ImageStorageService imageStorageService;
	private final UserOAuthCredentialRepository userOAuthCredentialRepository;
	private final AppleOAuthRefreshTokenExchanger appleOAuthRefreshTokenExchanger;

	@Transactional(readOnly = true)
	public UserAccountResponse getUserAccount(Long userId) {
		User user = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(UserNotFoundException::new);

		return UserAccountResponse.from(user);
	}

	@Transactional
	public TokenClaimsResult getOrCreateTokenResult(
		String oauthId,
		OAuthProvider oAuthProvider,
		String email,
		String authorizationCode,
		Boolean termsAgreed)
	{
		User user = userRepository.findByOauthIdAndOauthProviderAndDeletedAtIsNull(oauthId, oAuthProvider)
			.orElseGet(() -> createOAuthUser(oauthId, oAuthProvider, email, termsAgreed));

		ensureOAuthCredential(user, authorizationCode);

		return new TokenClaimsResult(user.getId(), user.getRole().name());
	}

	private User createOAuthUser(
		String oauthId,
		OAuthProvider oAuthProvider,
		String email,
		Boolean termsAgreed)
	{
		if (!Boolean.TRUE.equals(termsAgreed)) {
			throw new BaseException(org.sopt.user.code.ErrorCode.REQUIRED_AGREEMENT_NOT_ACCEPTED);
		}

		return userRepository.save(User.builder()
			.role(UserRole.ROLE_USER)
			.oauthId(oauthId)
			.oauthProvider(oAuthProvider)
			.email(email)
			.termsAgreedAt(LocalDateTime.now())
			.build());
	}

	private void ensureOAuthCredential(User user, String authorizationCode) {
		if (user.getOauthProvider() != OAuthProvider.APPLE) {
			return;
		}

		if (userOAuthCredentialRepository.existsByUserId(user.getId())) {
			return;
		}

		if (!StringUtils.hasText(authorizationCode)) {
			throw new AuthorizationCodeRequiredException();
		}

		String refreshToken = appleOAuthRefreshTokenExchanger.exchangeForRefreshToken(
			user.getOauthProvider(), authorizationCode, user.getOauthId());

		UserOAuthCredential userOAuthCredential = UserOAuthCredential.builder()
			.user(user)
			.refreshToken(refreshToken)
			.build();

		userOAuthCredentialRepository.save(userOAuthCredential);
	}

	@Transactional(readOnly = true)
	public boolean existsById(Long userId) {
		return userRepository.existsByIdAndDeletedAtIsNull(userId);
	}


	private String toImageUrl(String imageKey) {
		return imageKey == null ? null : imageStorageService.getImageUrl(imageKey);
	}
}

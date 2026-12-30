package org.sopt.auth.repository;

import java.time.Duration;

import org.sopt.common.util.TokenHasher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {
	private static final String VALID_VALUE = "valid";

	private final RedisTemplate<String, String> redisTemplate;

	public void save(String token, Duration ttl) {
		redisTemplate.opsForValue().set(TokenHasher.hash(token), VALID_VALUE, ttl);
	}

	public boolean isValidHash(String tokenHash) {
		return VALID_VALUE.equals(redisTemplate.opsForValue().get(tokenHash));
	}

	public boolean deleteIfExists(String token) {
		return Boolean.TRUE.equals(redisTemplate.delete(TokenHasher.hash(token)));
	}

	public void deleteByToken(String token) {
		redisTemplate.delete(TokenHasher.hash(token));
	}

	public void deleteHash(String tokenHash) {
		redisTemplate.delete(tokenHash);
	}
}

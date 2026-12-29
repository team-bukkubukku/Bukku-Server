package org.sopt.auth.jwt;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.sopt.auth.config.JwtProperties;
import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.auth.exception.TokenExpiredException;
import org.sopt.user.entity.UserRole;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtProcessor {

	private final SecretKey jwtSecretKey;
	private final JwtProperties jwtProperties;

	/*
	* token 검증 후 payload 반환
	* Claims는 Payload에 담긴 데이터를 관리하기 위한 타입 (get~~ 메서드로 원하는 클레임 조회 가능)
	* */
	public Claims validate(String token) {
		try {
			return Jwts.parser()
				.verifyWith(jwtSecretKey)
				.requireIssuer(jwtProperties.issuer())
				.build()
				.parseSignedClaims(token)
				.getPayload();
		} catch (ExpiredJwtException e) {
			throw new TokenExpiredException();
		} catch (JwtException e) {
			throw new InvalidTokenException();
		}
	}

	// validate()로 가져온 claims에서 UserId 추출
	public Long extractUserId(Claims claims) {
		try {
			return Long.parseLong(claims.getSubject());
		} catch (NumberFormatException e) {
			throw new InvalidTokenException();
		}
	}

	// TokenType 추출
	public TokenType extractTokenType(Claims claims) {
		String type = claims.get(JwtClaimKeys.TOKEN_TYPE.getKey(), String.class);

		try {
			return TokenType.valueOf(type.toUpperCase());
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new InvalidTokenException();
		}
	}

	// UserRole 추출
	public UserRole extractUserRole(Claims claims) {
		String role = claims.get(JwtClaimKeys.USER_ROLE.getKey(), String.class);
		try {
			return UserRole.valueOf(role.toUpperCase());
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new InvalidTokenException();
		}
	}

	// 만료시간 추출
	public Instant extractExpiration(Claims claims) {
		return claims.getExpiration().toInstant();
	}

	public String issueAccessToken(Long userId, String role) {
		return issueToken(TokenType.ACCESS, userId, role);
	}

	public String issueRefreshToken(Long userId, String role) {
		return issueToken(TokenType.REFRESH, userId, role);
	}

	private String issueToken(TokenType tokenType, long userId, String role) {
		Instant now = Instant.now();

		Instant expiration = switch (tokenType) {
			case ACCESS -> now.plusMillis(jwtProperties.accessTokenExpiryMs());
			case REFRESH -> now.plusMillis(jwtProperties.refreshTokenExpiryMs());
		};

		return Jwts.builder()
			.id(UUID.randomUUID().toString())
			.subject(String.valueOf(userId))
			.issuer(jwtProperties.issuer())
			.claim(JwtClaimKeys.TOKEN_TYPE.getKey(), tokenType.value())
			.claim(JwtClaimKeys.USER_ROLE.getKey(), role)
			.issuedAt(Date.from(now))
			.expiration(Date.from(expiration))
			.signWith(jwtSecretKey)
			.compact();
	}
}

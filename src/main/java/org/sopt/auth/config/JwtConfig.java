package org.sopt.auth.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class JwtConfig {
	private final JwtProperties jwtProperties;

	// application.yml에서 등록한 문자열 형태의 비밀키를 SecretKey 객체로 변환
	@Bean
	SecretKey secretKey() {
		return Keys.hmacShaKeyFor(
			Decoders.BASE64.decode(jwtProperties.secret())
		);
	}
}

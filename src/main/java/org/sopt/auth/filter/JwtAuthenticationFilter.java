package org.sopt.auth.filter;

import java.io.IOException;
import java.util.List;

import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.auth.jwt.JwtProcessor;
import org.sopt.auth.jwt.TokenType;
import org.sopt.auth.repository.TokenBlacklistRepository;
import org.sopt.common.exception.BaseException;
import org.sopt.common.util.TokenExtractor;
import org.sopt.user.entity.UserRole;
import org.sopt.user.service.UserService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtProcessor jwtProcessor;
	private final TokenBlacklistRepository tokenBlacklistRepository;
	private final UserService userService;
	/*
	* 필터에서 발생한 예외는 GlobalExceptionHandler에서 처리할 수 없기 때문에
	* HandlerExceptionResolver를 주입받아서 예외처리를 위임
	* 이렇게 하면 GlobalExceptionHandler에서 예외처리 가능해짐
	* */
	private final HandlerExceptionResolver handlerExceptionResolver;

	public JwtAuthenticationFilter(
		JwtProcessor jwtProcessor,
		TokenBlacklistRepository tokenBlacklistRepository,
		UserService userService,
		@Qualifier("handlerExceptionResolver")	// HandlerExceptionResolver를 구현한 빈이 여러개일 경우 어떤 빈을 주입할지 결정
		HandlerExceptionResolver handlerExceptionResolver
	) {
		this.jwtProcessor = jwtProcessor;
		this.tokenBlacklistRepository = tokenBlacklistRepository;
		this.userService = userService;
		this.handlerExceptionResolver = handlerExceptionResolver;
	}

	// 필터 실행하지 않는 HTTP 요청 확인
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return AuthWhiteList.isPermitted(request);
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {

		try {
			String accessToken = TokenExtractor.extract(request.getHeader(HttpHeaders.AUTHORIZATION));

			if (accessToken != null) {
				if (tokenBlacklistRepository.isBlacklisted(accessToken)) {
					throw new InvalidTokenException();
				}

				Claims claims = jwtProcessor.validate(accessToken);
				if (jwtProcessor.extractTokenType(claims) != TokenType.ACCESS) {
					throw new InvalidTokenException();
				}

				long userId = jwtProcessor.extractUserId(claims);
				UserRole role = jwtProcessor.extractUserRole(claims);

				if (!userService.existsById(userId)) {
					throw new InvalidTokenException();
				}

				SecurityContextHolder.getContext().setAuthentication(
					new UsernamePasswordAuthenticationToken(
						userId,
						null,
						List.of(new SimpleGrantedAuthority(role.name()))
					)
				);
			}
		} catch (BaseException e) {
			SecurityContextHolder.clearContext();
			handlerExceptionResolver.resolveException(request, response, null, e);
			return;
		}

		filterChain.doFilter(request, response);
	}
}

package org.sopt.auth.filter;

import java.io.IOException;

import org.sopt.auth.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
// Spring Security의 인증·인가 과정에서 발생한 예외를 GlobalExceptionHandler에서 처리하도록 연결하는 클래스
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
	private final HandlerExceptionResolver handlerExceptionResolver;

	public JwtAuthenticationEntryPoint(
		@Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver
	) {
		this.handlerExceptionResolver = handlerExceptionResolver;
	}

	@Override
	public void commence(
		HttpServletRequest request,
		HttpServletResponse response,
		AuthenticationException authException
	) throws IOException, ServletException {
		handlerExceptionResolver.resolveException(
			request,
			response,
			null,
			new UnauthorizedException()
		);
	}
}

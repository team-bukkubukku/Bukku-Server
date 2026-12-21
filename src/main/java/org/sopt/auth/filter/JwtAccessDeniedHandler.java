package org.sopt.auth.filter;

import org.sopt.auth.exception.ForbiddenException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
// 인증은 완료됐지만 해당 API에 접근할 권한이 없는 경우 발생하는 예외를 처리하는 클래스
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
	private final HandlerExceptionResolver handlerExceptionResolver;

	public JwtAccessDeniedHandler(
		@Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver
	) {
		this.handlerExceptionResolver = handlerExceptionResolver;
	}

	@Override
	public void handle(
		HttpServletRequest request,
		HttpServletResponse response,
		AccessDeniedException accessDeniedException
	) {
		handlerExceptionResolver.resolveException(
			request,
			response,
			null,
			new ForbiddenException()
		);
	}
}

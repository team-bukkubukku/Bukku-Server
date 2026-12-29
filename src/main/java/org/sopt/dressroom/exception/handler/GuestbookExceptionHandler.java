package org.sopt.dressroom.exception.handler;

import java.util.List;

import org.sopt.common.response.ApiResponse;
import org.sopt.dressroom.code.ErrorCode;
import org.sopt.dressroom.controller.GuestbookController;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = GuestbookController.class)
public class GuestbookExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		List<FieldError> errors = e.getBindingResult().getFieldErrors();
		boolean onlyContentTooLong = !errors.isEmpty() && errors.stream()
			.allMatch(error -> "content".equals(error.getField()) && "Size".equals(error.getCode()));
		return createResponse(onlyContentTooLong ? ErrorCode.GUESTBOOK_CONTENT_TOO_LONG : ErrorCode.INVALID_REQUEST);
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
	public ResponseEntity<ApiResponse<Void>> handleInvalidRequest(Exception e) {
		return createResponse(ErrorCode.INVALID_REQUEST);
	}

	private ResponseEntity<ApiResponse<Void>> createResponse(ErrorCode code) {
		return ResponseEntity
			.status(code.getStatus())
			.body(ApiResponse.failure(code));
	}
}

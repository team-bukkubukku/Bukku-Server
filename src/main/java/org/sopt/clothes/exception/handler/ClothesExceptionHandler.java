package org.sopt.clothes.exception.handler;

import java.util.List;

import org.sopt.clothes.code.ErrorCode;
import org.sopt.clothes.controller.ClothesController;
import org.sopt.common.response.ApiResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = ClothesController.class)
public class ClothesExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		List<FieldError> errors = e.getBindingResult().getFieldErrors();
		boolean onlyNameTooLong = !errors.isEmpty() && errors.stream()
			.allMatch(error -> "name".equals(error.getField()) && "Size".equals(error.getCode()));
		return createResponse(onlyNameTooLong ? ErrorCode.CLOTHES_NAME_TOO_LONG : ErrorCode.INVALID_REQUEST);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
		return createResponse(ErrorCode.INVALID_REQUEST);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
		return createResponse(ErrorCode.CATEGORY_REQUIRED);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
		return createResponse("category".equals(e.getName()) ? ErrorCode.INVALID_CATEGORY : ErrorCode.INVALID_REQUEST);
	}

	private ResponseEntity<ApiResponse<Void>> createResponse(ErrorCode code) {
		return ResponseEntity
			.status(code.getStatus())
			.body(ApiResponse.failure(code));
	}
}

package com.practice.payment_reconciliation.exception_handler;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.practice.payment_reconciliation.constants.ErrorCode;
import com.practice.payment_reconciliation.exception.CustomException;
import com.practice.payment_reconciliation.model.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Gives every failure the same {@link ErrorResponse} body. Spring MVC's own
 * exceptions (bad JSON, unknown path, wrong method) keep their HTTP status.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(CustomException.class)
	ResponseEntity<ErrorResponse> handleApplicationException(CustomException exception) {
		log.info("Request rejected: {}", exception.getErrorCode());
		ErrorCode errorCode = exception.getErrorCode();
		return new ResponseEntity<>(body(errorCode), errorCode.getDefaultHttpStatus());
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
		log.error("Something went wrong.", exception);
		ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
		return new ResponseEntity<>(body(errorCode), errorCode.getDefaultHttpStatus());
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object ignored,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ErrorCode errorCode;
		if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
			errorCode = ErrorCode.NOT_FOUND;
		} else if (status.is4xxClientError()) {
			errorCode = ErrorCode.INVALID_REQUEST;
		} else {
			log.error("Something went wrong.", exception);
			errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
		}
		return new ResponseEntity<>(body(errorCode), headers, status);
	}

	private static ErrorResponse body(ErrorCode errorCode) {
		return new ErrorResponse(errorCode.getErrorCode(), errorCode.getMessage());
	}
}

package com.practice.payment_reconciliation.constants;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

	INVALID_REQUEST("INVALID_REQUEST", "The request is invalid.", HttpStatus.BAD_REQUEST),
	NOT_FOUND("NOT_FOUND", "Not found.", HttpStatus.NOT_FOUND),
	INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "Something went wrong.", HttpStatus.INTERNAL_SERVER_ERROR);

	private final String errorCode;
	private final String message;
	private final HttpStatus defaultHttpStatus;
}

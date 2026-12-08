package com.practice.payment_reconciliation.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error body returned for failed requests.")
public record ErrorResponse(
		@Schema(description = "Machine-readable error code") String errorCode,
		@Schema(description = "Human-readable message") String message) {
}

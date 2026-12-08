package com.practice.payment_reconciliation.configuration;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.practice.payment_reconciliation.constants.ErrorCode;

/**
 * Declares the endpoint-specific {@link ErrorCode}s a controller method can
 * return, so they show up as named examples in the OpenAPI document. Codes that
 * apply to every endpoint are added by {@code SwaggerConfig}.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ApiErrors {

	ErrorCode[] value();
}

package com.practice.payment_reconciliation.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	/**
	 * Path-based versioning ({@code /api/1/...}). Only paths under {@code /api/}
	 * carry a version, so Swagger UI and actuator paths are left alone.
	 */
	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer.usePathSegment(1, requestPath -> requestPath.value().startsWith("/api/"))
				.setVersionRequired(false)
				.setDefaultVersion("1");
	}
}

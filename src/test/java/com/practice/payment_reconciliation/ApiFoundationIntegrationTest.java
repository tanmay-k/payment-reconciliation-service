package com.practice.payment_reconciliation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practice.payment_reconciliation.configuration.ApiErrors;
import com.practice.payment_reconciliation.constants.ErrorCode;
import com.practice.payment_reconciliation.exception.CustomException;

/**
 * Checks the shared API plumbing (versioning, error body, OpenAPI document)
 * against a test-only endpoint, since there are no real endpoints yet.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ApiFoundationIntegrationTest.ProbeConfiguration.class)
class ApiFoundationIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void applicationErrorUsesTheSharedErrorBody() throws Exception {
		mockMvc.perform(post("/api/1/probe").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
	}

	@Test
	void malformedBodyIsReportedAsInvalidRequest() throws Exception {
		mockMvc.perform(post("/api/1/probe").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
	}

	@Test
	void unknownPathIsNotAServerError() throws Exception {
		mockMvc.perform(get("/api/1/does-not-exist"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
	}

	@Test
	void openApiDocumentListsErrorExamples() throws Exception {
		mockMvc.perform(get("/v3/api-docs/v1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Payment Reconciliation API"))
				.andExpect(jsonPath(
						"$.paths['/api/1/probe'].post.responses['404'].content['application/json'].examples.NOT_FOUND")
						.exists());
	}

	@TestConfiguration
	static class ProbeConfiguration {

		@Bean
		ProbeController probeController() {
			return new ProbeController();
		}
	}

	@RestController
	@RequestMapping(path = "/api/1", version = "1")
	static class ProbeController {

		@ApiErrors(ErrorCode.NOT_FOUND)
		@PostMapping("/probe")
		void probe(@RequestBody Object body) {
			throw new CustomException(ErrorCode.NOT_FOUND);
		}
	}
}

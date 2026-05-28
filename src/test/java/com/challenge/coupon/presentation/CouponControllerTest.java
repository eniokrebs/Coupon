package com.challenge.coupon.presentation;

import com.challenge.coupon.exception.ApplicationMessage;
import com.challenge.coupon.infrastructure.CouponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(statements = "delete from coupons", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(statements = "delete from coupons", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CouponControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CouponRepository repository;

	@Test
	void createsCouponSanitizingSpecialCharacters() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validCouponJson("ABC-123", "0.8", "2026-05-28T12:00:00Z", false)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.code").value("ABC123"))
				.andExpect(jsonPath("$.description").value("Valid coupon"))
				.andExpect(jsonPath("$.discountValue").value(0.8))
				.andExpect(jsonPath("$.expirationDate").value("2026-05-28T12:00:00Z"))
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andExpect(jsonPath("$.published").value(false))
				.andExpect(jsonPath("$.redeemed").value(false));

		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void createsCouponAlreadyPublished() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validCouponJson("ABC123", "0.8", "2026-05-28T12:00:00Z", true)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.published").value(true));
	}

	@Test
	void createsCouponAsNotPublishedWhenPublishedIsOmitted() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "code": "ABC123",
								  "description": "Valid coupon",
								  "discountValue": 0.8,
								  "expirationDate": "2026-05-28T12:00:00Z"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.published").value(false));
	}

	@Test
	void createsCouponWithMinimumDiscountValue() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validCouponJson("ABC123", "0.5", "2026-05-28T12:00:00Z", false)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.discountValue").value(0.5));
	}

	@Test
	void createsCouponWithDiscountValueWithoutBusinessMaximum() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validCouponJson("ABC123", "999999999999999999999999.99", "2026-05-28T12:00:00Z", false)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.discountValue").value(999999999999999999999999.99));
	}

	@ParameterizedTest
	@MethodSource("invalidBusinessCreationRequests")
	void rejectsCouponCreationWhenBusinessRuleIsInvalid(String body, String expectedDetail) throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(expectedDetail));

		assertThat(repository.count()).isZero();
	}

	static Stream<Arguments> invalidBusinessCreationRequests() {
		return Stream.of(
				Arguments.of(validCouponJson("AB-12", "0.8", "2026-05-28T12:00:00Z", false),
						ApplicationMessage.INVALID_CODE_LENGTH.text()),
				Arguments.of(validCouponJson("ABC-1234", "0.8", "2026-05-28T12:00:00Z", false),
						ApplicationMessage.INVALID_CODE_LENGTH.text()),
				Arguments.of(validCouponJson("ABC123", "0.49", "2026-05-28T12:00:00Z", false),
						ApplicationMessage.DISCOUNT_VALUE_BELOW_MINIMUM.text()),
				Arguments.of(validCouponJson("ABC123", "0.8", "2026-05-26T12:00:00Z", false),
						ApplicationMessage.EXPIRATION_DATE_IN_THE_PAST.text())
		);
	}

	@ParameterizedTest
	@MethodSource("invalidRequestBodyCreationRequests")
	void rejectsCouponCreationWhenRequestBodyIsInvalid(String body) throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(ApplicationMessage.REQUEST_BODY_INVALID.text()));

		assertThat(repository.count()).isZero();
	}

	static Stream<String> invalidRequestBodyCreationRequests() {
		return Stream.of(
				"""
						{
						  "code": "",
						  "description": "Valid coupon",
						  "discountValue": 0.8,
						  "expirationDate": "2026-05-28T12:00:00Z",
						  "published": false
						}
						""",
				"""
						{
						  "description": "Valid coupon",
						  "discountValue": 0.8,
						  "expirationDate": "2026-05-28T12:00:00Z",
						  "published": false
						}
						""",
				"""
						{
						  "code": "ABC123",
						  "description": "",
						  "discountValue": 0.8,
						  "expirationDate": "2026-05-28T12:00:00Z",
						  "published": false
						}
						""",
				"""
						{
						  "code": "ABC123",
						  "discountValue": 0.8,
						  "expirationDate": "2026-05-28T12:00:00Z",
						  "published": false
						}
						""",
				"""
						{
						  "code": "ABC123",
						  "description": "Valid coupon",
						  "expirationDate": "2026-05-28T12:00:00Z",
						  "published": false
						}
						""",
				"""
						{
						  "code": "ABC123",
						  "description": "Valid coupon",
						  "discountValue": 0.8,
						  "published": false
						}
						"""
		);
	}

	@Test
	void rejectsCreationWithMalformedJson() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{"))
				.andExpect(status().isBadRequest());

		assertThat(repository.count()).isZero();
	}

	@Test
	void rejectsCreationWithInvalidExpirationDateFormat() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "code": "ABC123",
								  "description": "Valid coupon",
								  "discountValue": 0.8,
								  "expirationDate": "invalid-date",
								  "published": false
								}
								"""))
				.andExpect(status().isBadRequest());

		assertThat(repository.count()).isZero();
	}

	@Test
	void rejectsCreationWithUnsupportedMediaType() throws Exception {
		mockMvc.perform(post("/coupon")
						.contentType(MediaType.TEXT_PLAIN)
						.content("ABC123"))
				.andExpect(status().isUnsupportedMediaType());

		assertThat(repository.count()).isZero();
	}

	@Test
	void findsCouponById() throws Exception {
		String id = createCouponAndReturnId();

		mockMvc.perform(get("/coupon/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.code").value("ABC123"))
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andExpect(jsonPath("$.published").value(true));
	}

	@Test
	void findsDeletedCouponByIdPreservingRegisteredInformation() throws Exception {
		String id = createCouponAndReturnId();
		mockMvc.perform(delete("/coupon/{id}", id)).andExpect(status().isNoContent());

		mockMvc.perform(get("/coupon/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.code").value("ABC123"))
				.andExpect(jsonPath("$.description").value("Valid coupon"))
				.andExpect(jsonPath("$.status").value("DELETED"));
	}

	@Test
	void returnsNotFoundWhenCouponDoesNotExist() throws Exception {
		UUID id = UUID.randomUUID();

		mockMvc.perform(get("/coupon/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value(ApplicationMessage.COUPON_NOT_FOUND.format(id)));
	}

	@Test
	void rejectsFindByIdWithInvalidUuid() throws Exception {
		mockMvc.perform(get("/coupon/{id}", "invalid-uuid"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void softDeletesCoupon() throws Exception {
		String id = createCouponAndReturnId();

		mockMvc.perform(delete("/coupon/{id}", id))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		assertThat(repository.findById(UUID.fromString(id))).hasValueSatisfying(coupon -> {
			assertThat(coupon.getStatus().name()).isEqualTo("DELETED");
			assertThat(coupon.getCode()).isEqualTo("ABC123");
			assertThat(coupon.getDescription()).isEqualTo("Valid coupon");
			assertThat(coupon.getDiscountValue()).isEqualByComparingTo("0.8");
		});
	}

	@Test
	void returnsNotFoundWhenDeletingCouponThatDoesNotExist() throws Exception {
		UUID id = UUID.randomUUID();

		mockMvc.perform(delete("/coupon/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value(ApplicationMessage.COUPON_NOT_FOUND.format(id)));
	}

	@Test
	void rejectsDeletingCouponTwice() throws Exception {
		String id = createCouponAndReturnId();
		mockMvc.perform(delete("/coupon/{id}", id)).andExpect(status().isNoContent());

		mockMvc.perform(delete("/coupon/{id}", id))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value(ApplicationMessage.COUPON_ALREADY_DELETED.format(id)));
	}

	@Test
	void rejectsDeleteWithInvalidUuid() throws Exception {
		mockMvc.perform(delete("/coupon/{id}", "invalid-uuid"))
				.andExpect(status().isBadRequest());
	}

	private String createCouponAndReturnId() throws Exception {
		String response = mockMvc.perform(post("/coupon")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validCouponJson("ABC-123", "0.8", "2026-05-28T12:00:00Z", true)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return response.replaceAll(".*\\\"id\\\":\\\"([^\\\"]+)\\\".*", "$1");
	}

	private static String validCouponJson(String code, String discountValue, String expirationDate, boolean published) {
		return """
				{
				  "code": "%s",
				  "description": "Valid coupon",
				  "discountValue": %s,
				  "expirationDate": "%s",
				  "published": %s
				}
				""".formatted(code, discountValue, expirationDate, published);
	}

	@TestConfiguration
	static class TestClockConfig {

		@Bean
		@Primary
		Clock fixedClock() {
			return Clock.fixed(Instant.parse("2026-05-27T12:00:00Z"), ZoneOffset.UTC);
		}
	}
}

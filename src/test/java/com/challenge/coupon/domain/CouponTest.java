package com.challenge.coupon.domain;

import com.challenge.coupon.exception.ApplicationMessage;
import com.challenge.coupon.exception.CouponAlreadyDeletedException;
import com.challenge.coupon.exception.InvalidCouponException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTest {

	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-27T12:00:00Z"), ZoneOffset.UTC);

	@Test
	void createsCouponWithSanitizedCode() {
		Coupon coupon = Coupon.create(
				"ABC-123",
				"description",
				new BigDecimal("0.8"),
				Instant.parse("2026-05-28T12:00:00Z"),
				true,
				CLOCK
		);

		assertThat(coupon.getCode()).isEqualTo("ABC123");
		assertThat(coupon.getStatus()).isEqualTo(CouponStatus.ACTIVE);
		assertThat(coupon.isPublished()).isTrue();
		assertThat(coupon.isRedeemed()).isFalse();
	}

	@Test
	void rejectsCodeWithInvalidLengthAfterSanitization() {
		assertThatThrownBy(() -> Coupon.create(
				"AB-12",
				"description",
				new BigDecimal("0.8"),
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.INVALID_CODE_LENGTH.text());
	}

	@Test
	void rejectsBlankCode() {
		assertThatThrownBy(() -> Coupon.create(
				" ",
				"description",
				new BigDecimal("0.8"),
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.CODE_REQUIRED.text());
	}

	@Test
	void rejectsBlankDescription() {
		assertThatThrownBy(() -> Coupon.create(
				"ABC123",
				" ",
				new BigDecimal("0.8"),
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.DESCRIPTION_REQUIRED.text());
	}

	@Test
	void rejectsDiscountValueBelowMinimum() {
		assertThatThrownBy(() -> Coupon.create(
				"ABC123",
				"description",
				new BigDecimal("0.49"),
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.DISCOUNT_VALUE_BELOW_MINIMUM.text());
	}

	@Test
	void rejectsMissingDiscountValue() {
		assertThatThrownBy(() -> Coupon.create(
				"ABC123",
				"description",
				null,
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.DISCOUNT_VALUE_REQUIRED.text());
	}

	@Test
	void rejectsExpirationDateInThePast() {
		assertThatThrownBy(() -> Coupon.create(
				"ABC123",
				"description",
				new BigDecimal("0.5"),
				Instant.parse("2026-05-26T12:00:00Z"),
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.EXPIRATION_DATE_IN_THE_PAST.text());
	}

	@Test
	void rejectsMissingExpirationDate() {
		assertThatThrownBy(() -> Coupon.create(
				"ABC123",
				"description",
				new BigDecimal("0.5"),
				null,
				false,
				CLOCK
		)).isInstanceOf(InvalidCouponException.class)
				.hasMessageContaining(ApplicationMessage.EXPIRATION_DATE_REQUIRED.text());
	}

	@Test
	void deletesCouponOnlyOnce() {
		Coupon coupon = Coupon.create(
				"ABC123",
				"description",
				new BigDecimal("0.5"),
				Instant.parse("2026-05-28T12:00:00Z"),
				false,
				CLOCK
		);

		coupon.delete();

		assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
		assertThatThrownBy(coupon::delete).isInstanceOf(CouponAlreadyDeletedException.class);
	}
}

package com.challenge.coupon.domain;

import com.challenge.coupon.exception.CouponAlreadyDeletedException;
import com.challenge.coupon.exception.ApplicationMessage;
import com.challenge.coupon.exception.InvalidCouponException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "coupons")
public class Coupon {

	private static final int CODE_LENGTH = 6;
	private static final BigDecimal MINIMUM_DISCOUNT_VALUE = new BigDecimal("0.5");

	@Id
	private UUID id;

	@Column(nullable = false, length = CODE_LENGTH)
	private String code;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@Column(nullable = false)
	private BigDecimal discountValue;

	@Column(nullable = false)
	private Instant expirationDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CouponStatus status;

	@Column(nullable = false)
	private boolean published;

	@Column(nullable = false)
	private boolean redeemed;

	protected Coupon() {
	}

	private Coupon(
			UUID id,
			String code,
			String description,
			BigDecimal discountValue,
			Instant expirationDate,
			boolean published,
			Clock clock
	) {
		this.id = Objects.requireNonNull(id, ApplicationMessage.ID_REQUIRED.text());
		this.code = normalizeCode(code);
		this.description = requireText(description, ApplicationMessage.DESCRIPTION_REQUIRED);
		this.discountValue = validateDiscountValue(discountValue);
		this.expirationDate = validateExpirationDate(expirationDate, clock);
		this.status = CouponStatus.ACTIVE;
		this.published = published;
		this.redeemed = false;
	}

	public static Coupon create(
			String code,
			String description,
			BigDecimal discountValue,
			Instant expirationDate,
			boolean published,
			Clock clock
	) {
		return new Coupon(UUID.randomUUID(), code, description, discountValue, expirationDate, published, clock);
	}

	public void delete() {
		if (status == CouponStatus.DELETED) {
			throw new CouponAlreadyDeletedException(id);
		}
		status = CouponStatus.DELETED;
	}

	private static String normalizeCode(String value) {
		String normalized = requireText(value, ApplicationMessage.CODE_REQUIRED).replaceAll("[^A-Za-z0-9]", "");
		if (normalized.length() != CODE_LENGTH) {
			throw new InvalidCouponException(ApplicationMessage.INVALID_CODE_LENGTH);
		}
		return normalized;
	}

	private static BigDecimal validateDiscountValue(BigDecimal value) {
		if (value == null) {
			throw new InvalidCouponException(ApplicationMessage.DISCOUNT_VALUE_REQUIRED);
		}
		if (value.compareTo(MINIMUM_DISCOUNT_VALUE) < 0) {
			throw new InvalidCouponException(ApplicationMessage.DISCOUNT_VALUE_BELOW_MINIMUM);
		}
		return value;
	}

	private static Instant validateExpirationDate(Instant value, Clock clock) {
		if (value == null) {
			throw new InvalidCouponException(ApplicationMessage.EXPIRATION_DATE_REQUIRED);
		}
		if (value.isBefore(Instant.now(clock))) {
			throw new InvalidCouponException(ApplicationMessage.EXPIRATION_DATE_IN_THE_PAST);
		}
		return value;
	}

	private static String requireText(String value, ApplicationMessage message) {
		if (value == null || value.isBlank()) {
			throw new InvalidCouponException(message);
		}
		return value;
	}

	public UUID getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getDiscountValue() {
		return discountValue;
	}

	public Instant getExpirationDate() {
		return expirationDate;
	}

	public CouponStatus getStatus() {
		return status;
	}

	public boolean isPublished() {
		return published;
	}

	public boolean isRedeemed() {
		return redeemed;
	}
}

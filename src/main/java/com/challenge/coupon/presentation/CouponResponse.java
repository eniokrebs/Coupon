package com.challenge.coupon.presentation;

import com.challenge.coupon.domain.Coupon;
import com.challenge.coupon.domain.CouponStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CouponResponse(
		UUID id,
		String code,
		String description,
		BigDecimal discountValue,
		Instant expirationDate,
		CouponStatus status,
		Boolean published,
		Boolean redeemed
) {
	public static CouponResponse from(Coupon coupon) {
		return new CouponResponse(
				coupon.getId(),
				coupon.getCode(),
				coupon.getDescription(),
				coupon.getDiscountValue(),
				coupon.getExpirationDate(),
				coupon.getStatus(),
				coupon.isPublished(),
				coupon.isRedeemed()
		);
	}
}

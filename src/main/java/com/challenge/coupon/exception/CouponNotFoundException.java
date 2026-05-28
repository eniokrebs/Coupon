package com.challenge.coupon.exception;

import java.util.UUID;

public class CouponNotFoundException extends RuntimeException {

	public CouponNotFoundException(UUID id) {
		super(ApplicationMessage.COUPON_NOT_FOUND.format(id));
	}
}

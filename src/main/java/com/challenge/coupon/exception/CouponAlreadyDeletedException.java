package com.challenge.coupon.exception;

import java.util.UUID;

public class CouponAlreadyDeletedException extends RuntimeException {

	public CouponAlreadyDeletedException(UUID id) {
		super(ApplicationMessage.COUPON_ALREADY_DELETED.format(id));
	}
}

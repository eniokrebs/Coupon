package com.challenge.coupon.exception;

public class InvalidCouponException extends RuntimeException {

	public InvalidCouponException(ApplicationMessage message) {
		super(message.text());
	}
}

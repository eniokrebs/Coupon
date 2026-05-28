package com.challenge.coupon.application;

import com.challenge.coupon.domain.Coupon;
import com.challenge.coupon.exception.CouponNotFoundException;
import com.challenge.coupon.infrastructure.CouponRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class FindCouponByIdUseCase {

	private final CouponRepository repository;

	public FindCouponByIdUseCase(CouponRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public Coupon execute(UUID id) {
		return repository.findById(id).orElseThrow(() -> new CouponNotFoundException(id));
	}
}

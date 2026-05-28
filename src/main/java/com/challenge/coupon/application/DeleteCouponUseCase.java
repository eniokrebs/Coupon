package com.challenge.coupon.application;

import com.challenge.coupon.domain.Coupon;
import com.challenge.coupon.exception.CouponNotFoundException;
import com.challenge.coupon.infrastructure.CouponRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class DeleteCouponUseCase {

	private final CouponRepository repository;

	public DeleteCouponUseCase(CouponRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public void execute(UUID id) {
		Coupon coupon = repository.findById(id).orElseThrow(() -> new CouponNotFoundException(id));
		coupon.delete();
		repository.save(coupon);
	}
}

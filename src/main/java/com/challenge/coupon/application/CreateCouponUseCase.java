package com.challenge.coupon.application;

import com.challenge.coupon.domain.Coupon;
import com.challenge.coupon.infrastructure.CouponRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Component
public class CreateCouponUseCase {

	private final CouponRepository repository;
	private final Clock clock;

	public CreateCouponUseCase(CouponRepository repository, Clock clock) {
		this.repository = repository;
		this.clock = clock;
	}

	@Transactional
	public Coupon execute(CreateCouponCommand command) {
		Coupon coupon = Coupon.create(
				command.code(),
				command.description(),
				command.discountValue(),
				command.expirationDate(),
				command.publishedOrDefault(),
				clock
		);
		return repository.save(coupon);
	}
}

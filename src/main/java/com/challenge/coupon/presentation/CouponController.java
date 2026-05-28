package com.challenge.coupon.presentation;

import com.challenge.coupon.application.CreateCouponCommand;
import com.challenge.coupon.application.CreateCouponUseCase;
import com.challenge.coupon.application.DeleteCouponUseCase;
import com.challenge.coupon.application.FindCouponByIdUseCase;
import com.challenge.coupon.domain.Coupon;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/coupon")
public class CouponController {

	private final CreateCouponUseCase createCoupon;
	private final FindCouponByIdUseCase findCouponById;
	private final DeleteCouponUseCase deleteCoupon;

	public CouponController(
			CreateCouponUseCase createCoupon,
			FindCouponByIdUseCase findCouponById,
			DeleteCouponUseCase deleteCoupon
	) {
		this.createCoupon = createCoupon;
		this.findCouponById = findCouponById;
		this.deleteCoupon = deleteCoupon;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CouponResponse create(@Valid @RequestBody CreateCouponRequest request) {
		Coupon coupon = createCoupon.execute(new CreateCouponCommand(
				request.code(),
				request.description(),
				request.discountValue(),
				request.expirationDate(),
				request.published()
		));
		return CouponResponse.from(coupon);
	}

	@GetMapping("/{id}")
	public CouponResponse findById(@PathVariable UUID id) {
		return CouponResponse.from(findCouponById.execute(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		deleteCoupon.execute(id);
	}
}

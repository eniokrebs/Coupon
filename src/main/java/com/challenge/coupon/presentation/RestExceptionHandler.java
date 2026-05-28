package com.challenge.coupon.presentation;

import com.challenge.coupon.exception.ApplicationMessage;
import com.challenge.coupon.exception.CouponAlreadyDeletedException;
import com.challenge.coupon.exception.CouponNotFoundException;
import com.challenge.coupon.exception.InvalidCouponException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

	@ExceptionHandler(InvalidCouponException.class)
	ProblemDetail handleInvalidCoupon(InvalidCouponException exception) {
		return problem(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
		return problem(HttpStatus.BAD_REQUEST, ApplicationMessage.REQUEST_BODY_INVALID.text());
	}

	@ExceptionHandler(CouponNotFoundException.class)
	ProblemDetail handleNotFound(CouponNotFoundException exception) {
		return problem(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(CouponAlreadyDeletedException.class)
	ProblemDetail handleAlreadyDeleted(CouponAlreadyDeletedException exception) {
		return problem(HttpStatus.CONFLICT, exception.getMessage());
	}

	private static ProblemDetail problem(HttpStatus status, String detail) {
		ProblemDetail problem = ProblemDetail.forStatus(status);
		problem.setDetail(detail);
		return problem;
	}
}

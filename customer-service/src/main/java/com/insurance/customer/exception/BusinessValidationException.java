package com.insurance.customer.exception;

public class BusinessValidationException extends RuntimeException {

	public BusinessValidationException(String message) {
		super(message);
	}
}
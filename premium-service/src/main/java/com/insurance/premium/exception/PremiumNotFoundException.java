
package com.insurance.premium.exception;

public class PremiumNotFoundException extends RuntimeException {

    public PremiumNotFoundException(String message) {
        super(message);
    }
}

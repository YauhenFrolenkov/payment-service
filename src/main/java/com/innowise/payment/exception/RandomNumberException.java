package com.innowise.payment.exception;

public class RandomNumberException extends RuntimeException {
    public RandomNumberException(String message) {
        super(message);
    }

    public RandomNumberException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.subsphere.subsphere.exception;

public class ActiveSubscriptionExistsException
        extends RuntimeException {

    public ActiveSubscriptionExistsException(String message) {
        super(message);
    }
}
package com.messaging_service.exception;

public class ForbiddenContactException extends RuntimeException {
    public ForbiddenContactException(String message) {
        super(message);
    }
}

package com.messaging_service.exception;

/** Un service dont depend messaging-service (auth-service) ne repond pas : 503. */
public class DependencyUnavailableException extends RuntimeException {
    public DependencyUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

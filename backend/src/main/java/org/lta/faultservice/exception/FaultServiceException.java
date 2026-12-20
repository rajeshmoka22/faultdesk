package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public abstract class FaultServiceException extends RuntimeException {
    private final HttpStatus status;

    protected FaultServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

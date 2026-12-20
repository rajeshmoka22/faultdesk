package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidFaultOperationException extends FaultServiceException {
    public InvalidFaultOperationException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}

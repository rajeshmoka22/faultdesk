package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenOperationException extends FaultServiceException {
    public ForbiddenOperationException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}

package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class FaultNotFoundException extends FaultServiceException {
    public FaultNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Fault Not Found");
    }
}

package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class StaleFaultException extends FaultServiceException {
    public StaleFaultException() {
        super(HttpStatus.CONFLICT, "Stale data. Please refresh and try again");
    }
}

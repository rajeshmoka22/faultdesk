package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends FaultServiceException {
    public UserNotFoundException() {
        super(HttpStatus.NOT_FOUND, "User not found");
    }
}

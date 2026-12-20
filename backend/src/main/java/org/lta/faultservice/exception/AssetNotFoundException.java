package org.lta.faultservice.exception;

import org.springframework.http.HttpStatus;

public class AssetNotFoundException extends FaultServiceException {
    public AssetNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Asset Not Found");
    }
}

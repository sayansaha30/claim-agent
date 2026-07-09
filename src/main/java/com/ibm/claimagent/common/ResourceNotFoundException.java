package com.ibm.claimagent.common;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String errorCode;
    private final String claimId;

    public ResourceNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.claimId = null;
    }

    public ResourceNotFoundException(String errorCode, String message, String claimId) {
        super(message);
        this.errorCode = errorCode;
        this.claimId = claimId;
    }
}

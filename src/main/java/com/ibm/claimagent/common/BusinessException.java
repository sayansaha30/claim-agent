package com.ibm.claimagent.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;
    private final String claimId;

    public BusinessException(String errorCode, String message, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.claimId = null;
    }

    public BusinessException(String errorCode, String message, int httpStatus, String claimId) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.claimId = claimId;
    }
}

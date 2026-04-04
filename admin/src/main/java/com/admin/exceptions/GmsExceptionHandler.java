package com.admin.exceptions;

import lombok.Getter;

@Getter
public class GmsExceptionHandler extends RuntimeException {

    private final String errorCode;
    private final Object data;

    // throw with just error code → message loaded from yml
    public GmsExceptionHandler(String errorCode) {
        super();
        this.errorCode = errorCode;
        this.data = null;
    }

    // throw with error code + custom message override
    public GmsExceptionHandler(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.data = null;
    }

    // throw with error code + custom message + extra data
    public GmsExceptionHandler(String message, String errorCode, Object data) {
        super(message);
        this.errorCode = errorCode;
        this.data = data;
    }
}
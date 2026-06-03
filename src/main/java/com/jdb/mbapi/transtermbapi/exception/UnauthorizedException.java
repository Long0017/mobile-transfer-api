package com.jdb.mbapi.transtermbapi.exception;

public class UnauthorizedException extends RuntimeException {
    private static final long serialVersionUID = 895622082979476805L;

    String requestId;
    String functionName;
    String errorDesc;

    public UnauthorizedException(String requestId, String functionName, String message, String errorDesc) {
        super(message);
        this.requestId = requestId;
        this.functionName = functionName;
        this.errorDesc = errorDesc;
    }
}
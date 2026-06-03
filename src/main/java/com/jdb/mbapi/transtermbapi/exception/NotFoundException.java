package com.jdb.mbapi.transtermbapi.exception;

public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = -7316903070156188188L;

    String requestId;
    String functionName;
    String errorDesc;

    public NotFoundException(String requestId, String functionName, String message, String errorDesc) {
        super(message);
        this.requestId = requestId;
        this.functionName = functionName;
        this.errorDesc = errorDesc;
    }

}
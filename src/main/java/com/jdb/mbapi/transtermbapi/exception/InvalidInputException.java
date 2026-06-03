package com.jdb.mbapi.transtermbapi.exception;

public class InvalidInputException extends RuntimeException {
    private static final long serialVersionUID = 8956220829979476805L;

    String requestId;
    String functionName;
    String errorDesc;

    public InvalidInputException(String requestId, String functionName, String message, String errorDesc) {
        super(message);
        this.requestId = requestId;
        this.functionName = functionName;
        this.errorDesc = errorDesc;
    }

}
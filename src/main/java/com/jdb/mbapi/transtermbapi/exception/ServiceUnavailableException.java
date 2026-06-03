package com.jdb.mbapi.transtermbapi.exception;

public class ServiceUnavailableException extends RuntimeException {
    private static final long serialVersionUID = 8956220829979476803L;

    String requestId;
    String functionName;
    String errorDesc;

    public ServiceUnavailableException(String requestId, String functionName, String message, String errorDesc) {
        super(message);
        this.requestId = requestId;
        this.functionName = functionName;
        this.errorDesc = errorDesc;
    }

}

package com.jdb.mbapi.transtermbapi.exception;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class ApiErrorV2Model {

    private int code;
    private String status;
    private String resource;
    private String reason;
    private String message;

    public ApiErrorV2Model(HttpStatus status) {
        this.status = status.name();
        this.code = status.value();
        this.reason = status.getReasonPhrase();
    }

    public ApiErrorV2Model(HttpStatus status, String message, String reason) {
        this(status);
        this.message = message;
        this.reason = reason;
    }

    public ApiErrorV2Model(HttpStatus status, String message, String txnId, String reason) {
        this(status, message, reason);
    }

    public ApiErrorV2Model(HttpStatus status, String message, Throwable ex, String txnId, String reason) {
        this(status, message, reason);
    }
}

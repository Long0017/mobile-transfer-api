package com.jdb.mbapi.transtermbapi.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiError {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd hh:mm:ss.SSS", timezone = "Asia/Bangkok")
    private LocalDateTime timestamp;
    private Boolean success;
    private HttpStatus status;
    private String message;
    private String transactionId;
    private long nanoTime;
    private String debugMessage;

    private ApiError() {
        timestamp = LocalDateTime.now();
        success = false;
        nanoTime = System.nanoTime();
        this.transactionId = null;
    }

    ApiError(HttpStatus status) {
        this();
        this.success = false;
        this.status = status;
        this.transactionId = null;
    }

    ApiError(HttpStatus status, String message) {
        this();
        this.success = false;
        this.status = status;
        this.message = message;
        this.transactionId = null;
    }

    ApiError(HttpStatus status, String message, String txnId) {
        this();
        this.success = false;
        this.status = status;
        this.message = message;
        this.transactionId = txnId;
    }

    ApiError(HttpStatus status, String message, Throwable ex) {
        this();
        this.success = false;
        this.status = status;
        this.message = message;
        this.debugMessage = ex.getLocalizedMessage();
        this.transactionId = null;
    }

    ApiError(HttpStatus status, String message, Throwable ex, String txnId) {
        this();
        this.success = false;
        this.status = status;
        this.message = message;
        this.debugMessage = ex.getLocalizedMessage();
        this.transactionId = txnId;
    }
}

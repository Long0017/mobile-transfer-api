package com.jdb.mbapi.transtermbapi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorRes {
    private int code;
    private HttpStatus status;
    private String resource;
    private String reason;
    private String message;

    public ErrorRes(String transactionId,Integer code,HttpStatus httpStatus,String resource,String reason, String message) {
        this.code = code;
        this.status = httpStatus;
        this.resource = resource;
        this.reason = reason;
        this.message = message;
    }
}

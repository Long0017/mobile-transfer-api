package com.jdb.mbapi.transtermbapi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ResponseMessageV2 {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS", timezone = "Asia/Bangkok")
    private String status;
    private int code;
    private String resource;
    private String reason;
    private String transactionId;
    private String message;
    private Object data;
    private LocalDateTime timestamp;

    public ResponseMessageV2(String status,Integer code,String resource,String reason,String transactionId, Object data) {
        this.status = status;
        this.code = code;
        this.resource = resource;
        this.reason = reason;
        this.transactionId = transactionId;
        this.message = "SUCCESS";
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }
}

package com.jdb.mbapi.transtermbapi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ResponseMessage {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS", timezone = "Asia/Bangkok")
    private LocalDateTime timestamp;
    private Boolean success;
    private String message;
    private String transactionId;
    private Object data;

    public ResponseMessage(Boolean success, String message, String transactionId, Object data) {
        this.timestamp = LocalDateTime.now();
        this.success = success;
        this.message = message;
        this.transactionId = transactionId;
        this.data = data;
    }
}

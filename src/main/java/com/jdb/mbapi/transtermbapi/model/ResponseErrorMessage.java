package com.jdb.mbapi.transtermbapi.model;

import java.time.LocalDateTime;

import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseErrorMessage {
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.SSS", timezone = "Asia/Bangkok")
	private LocalDateTime timestamp;
	private Boolean success;
	private String message;
	private String transactionId;
	private HttpStatus status;
	private Number nanoTime;
	private String debugMessage;

	public ResponseErrorMessage(HttpStatus httpStatus, String message, String transactionId) {
		this.timestamp = LocalDateTime.now();
		this.success = false;
		this.message = message;
		this.status = httpStatus;
		this.nanoTime = System.nanoTime();
		this.transactionId = transactionId;
		this.debugMessage = "";

	}
}

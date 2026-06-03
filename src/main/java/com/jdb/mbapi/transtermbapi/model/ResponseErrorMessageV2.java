package com.jdb.mbapi.transtermbapi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ResponseErrorMessageV2 {
	private ErrorRes error;

	public ResponseErrorMessageV2(ErrorRes errorRes) {
		this.error = errorRes;
	}
}

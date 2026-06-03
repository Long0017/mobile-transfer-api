package com.jdb.mbapi.transtermbapi.controller;


import com.jdb.mbapi.transtermbapi.model.*;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class Response {

    @Autowired
    private LoggingService loggingService;

    public ResponseEntity<?> buildResponseEntity(String functionName, String transactionId, Object... data) {
        Object obj = (data.length > 0) ? data[0] : null;
        ResponseEntity<?> result = new ResponseEntity<>(new ResponseMessage(true, "SUCCESS", transactionId, obj), HttpStatus.OK);

        // log response data
        loggingService.logResSuccess(transactionId, functionName, data);

        return result;
    }
	public ResponseEntity<?> buildResponseEntityV2(String transactionId, HttpStatus httpStatus, String functionName, Object... data) {
		Object obj = (data.length > 0) ? data[0] : null;
		ResponseEntity<?> result = new ResponseEntity<>(new ResponseMessageV2(httpStatus.name(),httpStatus.value(),functionName,httpStatus.name(),transactionId,obj), httpStatus);

		// log response data
		loggingService.logResSuccess(transactionId, functionName, data);

		return result;
	}
    
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public ResponseEntity<?> buildErrorResponseEntity(String transation_id, HttpStatus httpStatus, String functionName,
			String message) {
		// Boolean success = Boolean.valueOf((httpStatus == HttpStatus.OK));
		ResponseEntity<?> result = new ResponseEntity(new ResponseErrorMessage(httpStatus, message, transation_id),
				httpStatus);

		// log response data
		loggingService.logResError(transation_id, functionName, String.valueOf(HttpStatus.BAD_REQUEST.value()), message,
				"");

		return result;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public ResponseEntity<?> buildErrorResponseEntityV2(String transation_id, HttpStatus httpStatus, String functionName, String message, String reason) {
		// Boolean success = Boolean.valueOf((httpStatus == HttpStatus.OK));
		ResponseEntity<?> result = new ResponseEntity(new ResponseErrorMessageV2(new ErrorRes(transation_id,httpStatus.value(), httpStatus,functionName,reason, message)),
				httpStatus);

		// log response data
		loggingService.logResError(transation_id, functionName, String.valueOf(HttpStatus.BAD_REQUEST.value()), message,
				"");

		return result;
	}
}

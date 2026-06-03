package com.jdb.mbapi.transtermbapi.exception;

import java.io.EOFException;
import java.io.IOException;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class HandleHTTPCheckForAbort {

	@Autowired
	private DefaultErrorAttributes defaultExceptionResolver;

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public void checkForAbort(HttpServletRequest request, HttpServletResponse response, RuntimeException exception) {
		//System.out.println(request);
		if (exception.getCause() instanceof EOFException) {
			ClientAbortException abortException = new ClientAbortException(exception.getCause());
			//System.out.println(abortException);
			abortException.addSuppressed(exception);
			try {
				response.getOutputStream().close();
			} catch (IOException ex) {
				abortException.addSuppressed(ex);
			}

			defaultExceptionResolver.resolveException(request, response, null, abortException);
		} else {
			throw exception;
		}
	}

}

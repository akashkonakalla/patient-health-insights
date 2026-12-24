package com.akash.patienthealthinsights.controller;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PatientController.class)
public class PatientErrorHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail invalidPatient(MethodArgumentNotValidException exception) {
		Map<String, String> errors = new TreeMap<>();
		for (var error : exception.getFieldErrors()) {
			errors.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Patient validation failed.");
		problem.setProperty("errors", errors);
		return problem;
	}
}

package com.akash.patienthealthinsights.controller;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.akash.patienthealthinsights.service.PatientNotFoundException;

@RestControllerAdvice(assignableTypes = { PatientController.class, FollowUpController.class })
public class PatientErrorHandler {

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail recordConflict() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				"The requested change conflicts with existing records.");
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ProblemDetail unsupportedContentType() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
				"Send the patient request body as application/json.");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail invalidPatientId() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Patient ID must be an integer.");
	}

	@ExceptionHandler(PatientNotFoundException.class)
	public ProblemDetail patientNotFound() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Patient not found.");
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail unreadableRequest() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Could not read the patient request body.");
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail invalidPatient(MethodArgumentNotValidException exception) {
		Map<String, String> errors = new TreeMap<>();
		for (var error : exception.getFieldErrors()) {
			errors.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		String detail = exception.getParameter().getContainingClass() == FollowUpController.class
				? "Follow-up validation failed." : "Patient validation failed.";
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
		problem.setProperty("errors", errors);
		return problem;
	}
}

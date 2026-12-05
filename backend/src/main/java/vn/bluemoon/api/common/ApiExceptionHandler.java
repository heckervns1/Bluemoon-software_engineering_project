package vn.bluemoon.api.common;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.core.annotation.Order;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> validation(
			MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		Map<String, String> fieldErrors = new TreeMap<>();
		for (FieldError error : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		ProblemDetail problem = problem(
				HttpStatus.BAD_REQUEST,
				"Validation failed",
				"Request contains invalid fields.",
				"VALIDATION_FAILED",
				request);
		problem.setProperty("fieldErrors", fieldErrors);
		return response(HttpStatus.BAD_REQUEST, problem);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ProblemDetail> malformedRequest(HttpMessageNotReadableException exception, HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Malformed request",
				"Request body is missing or invalid.",
				"MALFORMED_REQUEST",
				request));
	}

	@ExceptionHandler(UsernameAlreadyExistsException.class)
	public ResponseEntity<ProblemDetail> duplicateUsername(UsernameAlreadyExistsException exception, HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, problem(
				HttpStatus.CONFLICT,
				"Resource conflict",
				"An account with that username already exists.",
				"RESOURCE_CONFLICT",
				request));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ProblemDetail> invalidArgument(IllegalArgumentException exception, HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Invalid request",
				exception.getMessage(),
				"INVALID_REQUEST",
				request));
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ProblemDetail> notFound(NoResourceFoundException exception, HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, problem(
				HttpStatus.NOT_FOUND,
				"Not found",
				"The requested resource was not found.",
				"NOT_FOUND",
				request));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ProblemDetail> unexpected(Exception exception, HttpServletRequest request) {
		LOGGER.error("Unexpected API error on {} {}", request.getMethod(), request.getRequestURI());
		return response(HttpStatus.INTERNAL_SERVER_ERROR, problem(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Internal server error",
				"The request could not be completed.",
				"INTERNAL_ERROR",
				request));
	}

	@ExceptionHandler(vn.bluemoon.api.billing.BillingBusinessException.class)
	public ResponseEntity<ProblemDetail> billingError(
        vn.bluemoon.api.billing.BillingBusinessException exception,
        HttpServletRequest request) {
    	return response(exception.getStatus(), problem(
            exception.getStatus(),
            exception.getStatus().getReasonPhrase(),
            exception.getMessage(),
            exception.getCode(),
            request));
	}
	
	private ProblemDetail problem(
			HttpStatus status,
			String title,
			String detail,
			String code,
			HttpServletRequest request) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setType(URI.create("about:blank"));
		problem.setTitle(title);
		problem.setInstance(URI.create(request.getRequestURI()));
		problem.setProperty("code", code);
		return problem;
	}

	private ResponseEntity<ProblemDetail> response(HttpStatus status, ProblemDetail problem) {
		return ResponseEntity.status(status)
				.contentType(MediaType.APPLICATION_PROBLEM_JSON)
				.body(problem);
	}
	
}


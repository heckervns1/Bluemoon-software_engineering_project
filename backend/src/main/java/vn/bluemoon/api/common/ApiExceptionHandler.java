package vn.bluemoon.api.common;

import java.net.URI;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import vn.bluemoon.api.billing.BillingBusinessException;

/**
 * Bộ xử lý lỗi chung (bản gộp M2 + M3).
 * Nền là bản của M2; thêm handler BillingBusinessException của M3.
 */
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
	public ResponseEntity<ProblemDetail> malformedRequest(
			HttpMessageNotReadableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Malformed request",
				"Request body is missing or invalid.",
				"MALFORMED_REQUEST",
				request));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ProblemDetail> typeMismatch(
			MethodArgumentTypeMismatchException exception,
			HttpServletRequest request) {
		String detail = "Invalid value for parameter '" + exception.getName() + "'.";
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Invalid request",
				detail,
				"INVALID_REQUEST",
				request));
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ProblemDetail> missingParam(
			MissingServletRequestParameterException exception,
			HttpServletRequest request) {
		String detail = "Missing required parameter '" + exception.getParameterName() + "'.";
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Invalid request",
				detail,
				"INVALID_REQUEST",
				request));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ProblemDetail> accessDenied(
			AccessDeniedException exception,
			HttpServletRequest request) {
		return response(HttpStatus.FORBIDDEN, problem(
				HttpStatus.FORBIDDEN,
				"Forbidden",
				"You do not have permission to access this resource.",
				"FORBIDDEN",
				request));
	}

	@ExceptionHandler(UsernameAlreadyExistsException.class)
	public ResponseEntity<ProblemDetail> duplicateUsername(
			UsernameAlreadyExistsException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, problem(
				HttpStatus.CONFLICT,
				"Resource conflict",
				"An account with that username already exists.",
				"RESOURCE_CONFLICT",
				request));
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ProblemDetail> conflict(
			ConflictException exception,
			HttpServletRequest request) {
		String detail = exception.getMessage() != null ? exception.getMessage() : "Resource state conflict.";
		return response(HttpStatus.CONFLICT, problem(
				HttpStatus.CONFLICT,
				"Resource conflict",
				detail,
				"RESOURCE_CONFLICT",
				request));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ProblemDetail> illegalState(
			IllegalStateException exception,
			HttpServletRequest request) {
		String detail = exception.getMessage() != null ? exception.getMessage() : "Resource state conflict.";
		return response(HttpStatus.CONFLICT, problem(
				HttpStatus.CONFLICT,
				"Resource conflict",
				detail,
				"RESOURCE_CONFLICT",
				request));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ProblemDetail> dataIntegrity(
			DataIntegrityViolationException exception,
			HttpServletRequest request) {
		Throwable cause = exception.getMostSpecificCause() != null
				? exception.getMostSpecificCause()
				: exception;
		String msg = cause.getMessage() != null ? cause.getMessage().toUpperCase() : "";
		if (msg.contains("UNIQUE") || msg.contains("23505") || msg.contains("DUPLICATE")) {
			return response(HttpStatus.CONFLICT, problem(
					HttpStatus.CONFLICT,
					"Resource conflict",
					"Duplicate data violates unique constraint.",
					"RESOURCE_CONFLICT",
					request));
		}
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Invalid request",
				"Data violates database integrity constraints.",
				"INVALID_REQUEST",
				request));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ProblemDetail> invalidArgument(
			IllegalArgumentException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, problem(
				HttpStatus.BAD_REQUEST,
				"Invalid request",
				exception.getMessage(),
				"INVALID_REQUEST",
				request));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ProblemDetail> resourceNotFound(
			ResourceNotFoundException exception,
			HttpServletRequest request) {
		String detail = exception.getMessage() != null
				? exception.getMessage()
				: "The requested resource was not found.";
		return response(HttpStatus.NOT_FOUND, problem(
				HttpStatus.NOT_FOUND,
				"Not found",
				detail,
				"NOT_FOUND",
				request));
	}

	@ExceptionHandler(NoSuchElementException.class)
	public ResponseEntity<ProblemDetail> noSuchElement(
			NoSuchElementException exception,
			HttpServletRequest request) {
		String detail = exception.getMessage() != null
				? exception.getMessage()
				: "The requested resource was not found.";
		return response(HttpStatus.NOT_FOUND, problem(
				HttpStatus.NOT_FOUND,
				"Not found",
				detail,
				"NOT_FOUND",
				request));
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ProblemDetail> notFound(
			NoResourceFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, problem(
				HttpStatus.NOT_FOUND,
				"Not found",
				"The requested resource was not found.",
				"NOT_FOUND",
				request));
	}

	// M3: lỗi nghiệp vụ thu phí (EXACT_AMOUNT_REQUIRED, INVALID_PAYMENT_METHOD, ...)
	@ExceptionHandler(BillingBusinessException.class)
	public ResponseEntity<ProblemDetail> billingError(
			BillingBusinessException exception,
			HttpServletRequest request) {
		return response(exception.getStatus(), problem(
				exception.getStatus(),
				exception.getStatus().getReasonPhrase(),
				exception.getMessage(),
				exception.getCode(),
				request));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ProblemDetail> unexpected(
			Exception exception,
			HttpServletRequest request) {
		LOGGER.error("Unexpected API error on {} {}", request.getMethod(), request.getRequestURI(), exception);
		return response(HttpStatus.INTERNAL_SERVER_ERROR, problem(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Internal server error",
				"The request could not be completed.",
				"INTERNAL_ERROR",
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

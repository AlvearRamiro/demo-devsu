package com.devsu.demo.customer.presentation.rest.exception;

import com.devsu.demo.customer.application.exception.CustomerNotFoundException;
import com.devsu.demo.customer.application.exception.DuplicateIdNumberException;
import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionTimedOutException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String CODE = "code";

    @ExceptionHandler
    ProblemDetail handle(CustomerNotFoundException exception) {
        return problem(ErrorCode.CUSTOMER_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(DuplicateIdNumberException exception) {
        return problem(ErrorCode.ID_NUMBER_ALREADY_REGISTERED, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(InvalidCustomerException exception) {
        return problem(ErrorCode.VALIDATION_FAILED, exception.getMessage());
    }

    // CannotCreateTransactionException: no database connection was available in time
    @ExceptionHandler({
            QueryTimeoutException.class, TransactionTimedOutException.class, CannotCreateTransactionException.class})
    ProblemDetail handleTimeout(Exception exception) {
        log.warn("Request timed out", exception);
        ProblemDetail problem = problem(ErrorCode.REQUEST_TIMEOUT, "The request took too long. Try again later.");
        problem.setTitle("Request timed out");
        return problem;
    }

    @ExceptionHandler
    ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        ProblemDetail problem = problem(
                ErrorCode.INTERNAL_ERROR, "An unexpected error occurred. Try again later.");
        problem.setTitle("Unexpected error");
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> errors = exception.getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .toList();
        ProblemDetail body = exception.getBody();
        body.setProperty("errors", errors);
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    /** Adds a code to the errors that Spring creates itself, such as a wrong method or an invalid UUID. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(exception, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            HttpStatus httpStatus = HttpStatus.valueOf(status.value());
            problem.setProperty(CODE, httpStatus == HttpStatus.BAD_REQUEST ? ErrorCode.VALIDATION_FAILED.name() : httpStatus.name());
        }
        return response;
    }

    private static ProblemDetail problem(ErrorCode code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
        problem.setProperty(CODE, code.name());
        return problem;
    }
}

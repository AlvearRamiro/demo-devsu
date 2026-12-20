package com.devsu.demo.shared.presentation.rest.exception;

import com.devsu.demo.account.application.exception.AccountCustomerNotFoundException;
import com.devsu.demo.account.application.exception.AccountNotFoundException;
import com.devsu.demo.account.application.exception.CustomerLookupFailedException;
import com.devsu.demo.account.application.exception.DuplicateAccountNumberException;
import com.devsu.demo.account.application.exception.MovementNotFoundException;
import com.devsu.demo.account.domain.exception.AccountInactiveException;
import com.devsu.demo.account.domain.exception.InsufficientBalanceException;
import com.devsu.demo.account.domain.exception.InvalidAccountException;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import com.devsu.demo.customer.application.exception.CustomerHasAccountsException;
import com.devsu.demo.customer.application.exception.CustomerNotFoundException;
import com.devsu.demo.customer.application.exception.DuplicateIdNumberException;
import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import com.devsu.demo.report.application.exception.ReportCustomerNotFoundException;
import com.devsu.demo.report.domain.exception.InvalidReportPeriodException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionTimedOutException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns the exceptions of every module into RFC 9457 problem details with a stable code. */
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
    ProblemDetail handle(CustomerHasAccountsException exception) {
        return problem(ErrorCode.CUSTOMER_HAS_ACCOUNTS, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(AccountNotFoundException exception) {
        return problem(ErrorCode.ACCOUNT_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(AccountCustomerNotFoundException exception) {
        return problem(ErrorCode.CUSTOMER_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(DuplicateAccountNumberException exception) {
        return problem(ErrorCode.ACCOUNT_NUMBER_ALREADY_REGISTERED, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(CustomerLookupFailedException exception) {
        log.warn("Customer lookup failed", exception);
        return problem(ErrorCode.CUSTOMER_SERVICE_UNAVAILABLE, "Customers cannot be checked right now. Try again later.");
    }

    @ExceptionHandler
    ProblemDetail handle(AccountInactiveException exception) {
        return problem(ErrorCode.ACCOUNT_INACTIVE, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(InsufficientBalanceException exception) {
        return problem(ErrorCode.INSUFFICIENT_BALANCE, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(MovementNotFoundException exception) {
        return problem(ErrorCode.MOVEMENT_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(ReportCustomerNotFoundException exception) {
        return problem(ErrorCode.CUSTOMER_NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({
            InvalidCustomerException.class, InvalidAccountException.class, InvalidMovementException.class,
            InvalidReportPeriodException.class})
    ProblemDetail handleInvalid(RuntimeException exception) {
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

    // A GET with an id that is not a UUID asks for something that cannot exist: answer 404, not 400
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (exception instanceof MethodArgumentTypeMismatchException mismatch
                && mismatch.getParameter().hasParameterAnnotation(PathVariable.class)
                && request instanceof ServletWebRequest web
                && HttpMethod.GET.matches(web.getRequest().getMethod())) {
            ProblemDetail notFound = switch (mismatch.getName()) {
                case "customerId" -> problem(ErrorCode.CUSTOMER_NOT_FOUND, "Customer " + mismatch.getValue() + " not found");
                case "accountId" -> problem(ErrorCode.ACCOUNT_NOT_FOUND, "Account " + mismatch.getValue() + " not found");
                case "movementId" -> problem(ErrorCode.MOVEMENT_NOT_FOUND, "Movement " + mismatch.getValue() + " not found");
                default -> null;
            };
            if (notFound != null) {
                return handleExceptionInternal(exception, notFound, headers, HttpStatus.NOT_FOUND, request);
            }
        }
        return super.handleTypeMismatch(exception, headers, status, request);
    }

    /** Adds a code to the errors that Spring creates itself, such as a wrong method or an invalid UUID. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(exception, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem
                && (problem.getProperties() == null || !problem.getProperties().containsKey(CODE))) {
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

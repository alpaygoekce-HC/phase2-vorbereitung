package de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * A global exception handler that translates domain exceptions into HTTP error responses.
 */
@RestControllerAdvice
public final class GlobalExceptionHandler {

    /**
     * Handles entity not found exceptions.
     *
     * @param exception the exception
     * @return a not found response
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFound(final EntityNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * Handles the remaining onlineshop exceptions.
     *
     * @param exception the exception
     * @return a bad request response
     */
    @ExceptionHandler(OnlineshopException.class)
    public ProblemDetail handleOnlineshopException(final OnlineshopException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}

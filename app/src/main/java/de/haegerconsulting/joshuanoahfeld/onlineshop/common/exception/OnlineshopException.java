package de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception;

/**
 * A base exception for all exceptions thrown by the application.
 */
public class OnlineshopException extends RuntimeException {

    /**
     * Creates an instance of an {@code OnlineshopException} class.
     *
     * @param message the value for the {@code message} component
     */
    public OnlineshopException(final String message) {
        super(message);
    }
}

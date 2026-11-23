package de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception;

/**
 * An exception that is thrown when an entity is not found.
 */
public class EntityNotFoundException extends OnlineshopException {

    /**
     * Creates an instance of an {@code EntityNotFoundException} class.
     *
     * @param message the value for the {@code message} component
     */
    public EntityNotFoundException(final String message) {
        super(message);
    }
}

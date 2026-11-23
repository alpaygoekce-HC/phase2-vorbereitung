package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.EntityNotFoundException;
import lombok.Getter;

/**
 * An exception that is thrown when a user is not found.
 */
@Getter
public final class UserNotFoundException extends EntityNotFoundException {

    private final Long id;

    /**
     * Creates an instance of a {@code UserNotFoundException} class.
     *
     * @param id the value for the {@code id} component
     */
    public UserNotFoundException(final Long id) {
        super("User with id %d not found".formatted(id));
        this.id = id;
    }
}

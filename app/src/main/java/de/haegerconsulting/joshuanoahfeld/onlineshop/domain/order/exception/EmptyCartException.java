package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.OnlineshopException;
import lombok.Getter;

/**
 * An exception that is thrown when a cart is empty.
 */
@Getter
public final class EmptyCartException extends OnlineshopException {

    private final Long userId;

    /**
     * Creates an instance of a {@code EmptyCartException} class.
     *
     * @param userId the value for the {@code userId} component
     */
    public EmptyCartException(final Long userId) {
        super("Cart of userId %d is empty".formatted(userId));
        this.userId = userId;
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.EntityNotFoundException;
import lombok.Getter;

/**
 * An exception that is thrown when a cart item is not found.
 */
@Getter
public final class CartItemNotFoundException extends EntityNotFoundException {

    private final Long id;

    /**
     * Creates an instance of a {@code CartItemNotFoundException} class.
     *
     * @param id the value for the {@code id} component
     */
    public CartItemNotFoundException(final Long id) {
        super("Cart item with id %d not found".formatted(id));
        this.id = id;
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.OnlineshopException;
import lombok.Getter;

/**
 * An exception that is thrown when a cart item already exists.
 */
@Getter
public final class CartItemAlreadyExistsException extends OnlineshopException {

    private final Long userId;
    private final Long productId;

    /**
     * Creates an instance of a {@code CartItemAlreadyExistsException} class.
     *
     * @param userId the value for the {@code userId} component
     * @param productId the value for the {@code productId} component
     */
    public CartItemAlreadyExistsException(final Long userId, final Long productId) {
        super("Cart item already exists for user %d and product %d".formatted(userId, productId));
        this.userId = userId;
        this.productId = productId;
    }
}

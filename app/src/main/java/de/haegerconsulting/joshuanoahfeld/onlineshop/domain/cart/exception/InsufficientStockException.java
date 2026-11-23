package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.OnlineshopException;
import lombok.Getter;

/**
 * An exception that is thrown when there is not enough stock.
 */
@Getter
public final class InsufficientStockException extends OnlineshopException {

    private final Long productId;

    private final Integer quantity;

    private final Integer stock;

    /**
     * Creates an instance of a {@code NotEnoughStockException} class.
     *
     * @param productId the value for the {@code productId} component
     * @param quantity the value for the {@code quantity} component
     * @param stock the value for the {@code stock} component
     */
    public InsufficientStockException(
            final Long productId,
            final Integer quantity,
            final Integer stock
    ) {
        super("Insufficient stock for product %d. Requested %d, available %d"
                .formatted(productId, quantity, stock));
        this.productId = productId;
        this.quantity = quantity;
        this.stock = stock;
    }
}

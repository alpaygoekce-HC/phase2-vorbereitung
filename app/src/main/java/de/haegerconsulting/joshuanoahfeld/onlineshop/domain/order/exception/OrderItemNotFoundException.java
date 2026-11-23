package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.EntityNotFoundException;
import lombok.Getter;

/**
 * An exception that is thrown when an order item is not found.
 */
@Getter
public final class OrderItemNotFoundException extends EntityNotFoundException {

    private final Long id;

    /**
     * Creates an instance of a {@code OrderItemNotFoundException} class.
     *
     * @param id the value for the {@code id} component
     */
    public OrderItemNotFoundException(final Long id) {
        super("Order item with id %d not found".formatted(id));
        this.id = id;
    }
}

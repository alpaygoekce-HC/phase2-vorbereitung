package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.EntityNotFoundException;
import lombok.Getter;

/**
 * An exception that is thrown when an order is not found.
 */
@Getter
public final class OrderNotFoundException extends EntityNotFoundException {

    private final Long id;

    /**
     * Creates an instance of a {@code OrderNotFoundException} class.
     *
     * @param id the value for the {@code id} component
     */
    public OrderNotFoundException(final Long id) {
        super("Order with id " + id + " not found");
        this.id = id;
    }
}

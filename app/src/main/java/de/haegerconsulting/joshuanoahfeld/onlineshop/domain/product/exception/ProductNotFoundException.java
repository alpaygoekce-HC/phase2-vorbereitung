package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.EntityNotFoundException;
import lombok.Getter;

/**
 * An exception that is thrown when a product is not found.
 */
@Getter
public final class ProductNotFoundException extends EntityNotFoundException {

    private final Long id;

    /**
     * Creates an instance of a {@code ProductNotFoundException} class.
     *
     * @param id the value for the {@code id} component
     */
    public ProductNotFoundException(final Long id) {
        super("Product with id " + id + " not found");
        this.id = id;
    }
}

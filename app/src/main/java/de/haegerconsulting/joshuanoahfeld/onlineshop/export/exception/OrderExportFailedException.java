package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exception;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.exception.OnlineshopException;
import lombok.Getter;

/**
 * An exception that is thrown when an order export failed.
 */
@Getter
public final class OrderExportFailedException extends OnlineshopException {

    private final Long id;

    /**
     * Creates an instance of an {@code OrderExportFailedException} class.
     *
     * @param id the value for the {@code id} component
     */
    public OrderExportFailedException(final Long id) {
        super("Failed to export order with id %d".formatted(id));
        this.id = id;
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import de.haegerconsulting.joshuanoahfeld.onlineshop.export.model.OrderExport;

import java.io.OutputStream;

/**
 * An order exporter.
 */
public interface OrderExporter {

    /**
     * Creates an order export.
     *
     * @param order the order to export
     * @param target the target to write to
     */
    void export(final OrderExport order, final OutputStream target);

    /**
     * Returns the file extension.
     *
     * @return the file extension
     */
    String fileExtension();
}

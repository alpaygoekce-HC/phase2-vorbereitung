package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.exception.OrderExportFailedException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.model.OrderExport;

import java.io.IOException;
import java.io.OutputStream;

/**
 * An order exporter that uses Jackson.
 */
public abstract class JacksonOrderExporter implements OrderExporter {

    private final ObjectWriter writer;

    /**
     * Creates an instance of a {@code JacksonOrderExporter} class.
     *
     * @param mapper the value for the {@code mapper} component
     */
    protected JacksonOrderExporter(final ObjectMapper mapper) {
        this.writer = mapper.writerWithDefaultPrettyPrinter();
    }

    /**
     * Creates an order export using Jackson.
     *
     * @param order the order to export
     * @param target the target to write to
     * @throws OrderExportFailedException if the export fails
     */
    @Override
    public void export(final OrderExport order, final OutputStream target) {
        try {
            writer.writeValue(target, order);
        } catch (final IOException _) {
            throw new OrderExportFailedException(order.id());
        }
    }
}

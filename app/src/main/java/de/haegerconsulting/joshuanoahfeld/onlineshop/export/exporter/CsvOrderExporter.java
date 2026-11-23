package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import de.haegerconsulting.joshuanoahfeld.onlineshop.export.exception.OrderExportFailedException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.model.OrderExport;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * An order exporter for CSV.
 */
@Component
@Profile("csv")
public final class CsvOrderExporter implements OrderExporter {

    /**
     * Exports an order as CSV.
     *
     * @param order the order to export
     * @param target the target to write to
     * @throws OrderExportFailedException if the export fails
     */
    @Override
    public void export(final OrderExport order, final OutputStream target) {
        try (
                final var writer = new BufferedWriter(new OutputStreamWriter(
                        target, StandardCharsets.UTF_8
                ))
        ) {
            writer.write("orderId,userId,userFirstName,userLastName,userDateOfBirth,"
                    + "userGender,userCountry,userJob,productId,productName,category,price,"
                    + "quantity");
            writer.newLine();
            final var user = order.user();
            for (final var item : order.items()) {
                final var product = item.product();
                writer.write(
                        String.join(",",
                                sanitize(order.id()),
                                sanitize(user.id()),
                                sanitize(user.firstName()),
                                sanitize(user.lastName()),
                                sanitize(user.dateOfBirth()),
                                sanitize(user.gender()),
                                sanitize(user.country()),
                                sanitize(user.job()),
                                sanitize(product.id()),
                                sanitize(product.name()),
                                sanitize(product.category()),
                                sanitize(product.price()),
                                sanitize(item.quantity())
                        )
                );
                writer.newLine();
            }
            writer.flush();
        } catch (final IOException _) {
            throw new OrderExportFailedException(order.id());
        }
    }

    /**
     * Returns the file extension for CSV.
     *
     * @return csv
     */
    @Override
    public String fileExtension() {
        return "csv";
    }

    private String sanitize(@Nullable final Object value) {
        if (value == null) {
            return "";
        }
        final var text = value.toString();
        return text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r")
                ? "\"" + text.replace("\"", "\"\"") + "\"" : text;
    }
}

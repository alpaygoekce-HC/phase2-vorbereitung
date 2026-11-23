package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.exception.OrderExportFailedException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.model.OrderExport;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CsvOrderExporter.class})
@ActiveProfiles("csv")
class CsvOrderExporterTest {

    @Autowired
    private CsvOrderExporter exporter;

    @Test
    void export_validOrder_writesCsvContainingUserName() {
        final var target = new ByteArrayOutputStream();

        exporter.export(order("The Hobbit"), target);

        assertThat(target.toString(StandardCharsets.UTF_8)).contains("Joshua").contains("Feld");
    }

    @ParameterizedTest
    @ValueSource(strings = {"The, Hobbit", "\"The Hobbit\"", "The\n Hobbit", "The\r Hobbit"})
    void export_fieldWithSpecialCharacters_writesCsvContainingEscapedField(final String value) {
        final var target = new ByteArrayOutputStream();

        exporter.export(order(value), target);

        assertThat(target.toString(StandardCharsets.UTF_8)).contains("\"%s\"".formatted(value));
    }

    @Test
    void export_fieldWithNullValue_writesCsvContainingEmptyString() {
        final var target = new ByteArrayOutputStream();

        exporter.export(order(null), target);

        assertThat(target.toString(StandardCharsets.UTF_8)).contains(",,");
    }

    @Test
    void export_ioException_throwsOrderExportFailedException() {
        final var order = order("The Hobbit");
        final var target = new OutputStream() {
            @Override
            public void write(final int b) throws IOException {
                throw new IOException();
            }
        };

        assertThatExceptionOfType(OrderExportFailedException.class)
                .isThrownBy(() -> exporter.export(order, target));
    }

    @Test
    void fileExtension_returnsCsv() {
        assertThat(exporter.fileExtension()).isEqualTo("csv");
    }

    private OrderExport order(final String productName) {
        return new OrderExport(
                1L,
                new OrderExport.User(
                        1L,
                        "Joshua",
                        "Feld",
                        LocalDate.of(2001, Month.NOVEMBER, 20),
                        Gender.MAN,
                        "DE",
                        "IT-Consultant"
                ),
                List.of(new OrderExport.OrderItem(
                        1L,
                        new OrderExport.Product(
                                1L,
                                productName,
                                Category.BOOKS,
                                new BigDecimal("20")
                        ),
                        1
                ))
        );
    }
}

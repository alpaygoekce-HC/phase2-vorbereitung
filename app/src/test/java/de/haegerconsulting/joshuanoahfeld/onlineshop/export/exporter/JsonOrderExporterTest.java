package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.config.JacksonConfiguration;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.exception.OrderExportFailedException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.export.model.OrderExport;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
@ContextConfiguration(classes = {JacksonConfiguration.class, JsonOrderExporter.class})
@ActiveProfiles("json")
class JsonOrderExporterTest {

    @Autowired
    private JsonOrderExporter exporter;

    private OrderExport order;

    @BeforeEach
    void setup() {
        order = new OrderExport(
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
                                "The Hobbit",
                                Category.BOOKS,
                                new BigDecimal("20")
                        ),
                        1
                ))
        );
    }

    @Test
    void export_validOrder_writesJsonContainingUserName() {
        final var target = new ByteArrayOutputStream();

        exporter.export(order, target);

        assertThat(target.toString(StandardCharsets.UTF_8)).contains("Joshua").contains("Feld");
    }

    @Test
    void export_ioException_throwsOrderExportFailedException() {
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
    void fileExtension_returnsJson() {
        assertThat(exporter.fileExtension()).isEqualTo("json");
    }
}

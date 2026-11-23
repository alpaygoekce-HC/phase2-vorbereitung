package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllPriceHistoryEntriesCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.PriceHistoryEntryResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service.PriceHistoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(PriceHistoryController.class)
@AutoConfigureRestTestClient
class PriceHistoryControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private PriceHistoryService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void getAll_returnsOkWithListBody() {
        final var productId = 1L;
        final var result = new PriceHistoryEntryResult(
                1L, productId, new BigDecimal("20"), Instant.now(Clock.systemDefaultZone())
        );
        when(service.getAll(any())).thenReturn(List.of(result));

        client.get()
                .uri("/products/%d/price-history".formatted(productId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.[0].id").isEqualTo(result.id())
                .jsonPath("$.length()").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllPriceHistoryEntriesCommand.class);
        verify(service).getAll(captor.capture());
        assertThat(captor.getValue().productId()).isEqualTo(productId);
    }
}

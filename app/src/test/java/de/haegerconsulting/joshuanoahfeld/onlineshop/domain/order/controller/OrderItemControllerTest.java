package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrderItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service.OrderItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(OrderItemController.class)
@AutoConfigureRestTestClient
class OrderItemControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private OrderItemService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void getAll_returnsOkWithListBody() {
        final var orderId = 1L;
        final var result = new OrderItemResult(1L, orderId, 1L, 1);
        when(service.getAll(any())).thenReturn(List.of(result));

        client.get()
                .uri("/orders/%d/items".formatted(orderId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$.[0].id").isEqualTo(result.id())
                        .jsonPath("$.length()").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllOrderItemsCommand.class);
        verify(service).getAll(captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo(orderId);
    }

    @Test
    void get_returnsOkWithProductBody() {
        final var id = 1L;
        final var orderId = 1L;
        final var result = new OrderItemResult(id, orderId, 1L, 1);
        when(service.get(any())).thenReturn(result);

        client.get()
                .uri("/orders/%d/items/%d".formatted(orderId, id))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$.id").isEqualTo(result.id())
                        .jsonPath("$.orderId").isEqualTo(result.orderId())
                        .jsonPath("$.productId").isEqualTo(result.productId())
                        .jsonPath("$.quantity").isEqualTo(result.quantity());

        final var captor = ArgumentCaptor.forClass(GetOrderItemCommand.class);
        verify(service).get(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
    }
}

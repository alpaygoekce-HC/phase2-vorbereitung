package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.CreateOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.DeleteOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrdersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.CreateOrderDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(OrderController.class)
@AutoConfigureRestTestClient
class OrderControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private OrderService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void post_returnsCreatedWithLocationHeader() {
        when(service.create(any())).thenReturn(1L);

        final var dto = new CreateOrderDto(1L);
        client.post()
                .uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost/orders/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(CreateOrderCommand.class);
        verify(service).create(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(dto.userId());
    }

    @Test
    void getAll_returnsOkWithPageBody() {
        final var userId = 1L;
        final var result = new OrderResult(1L, userId, List.of(1L));
        when(service.getAll(any())).thenReturn(new PageImpl<>(List.of(result)));

        client.get()
                .uri("/orders?userId=%d".formatted(userId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$.content[0].id").isEqualTo(result.id())
                        .jsonPath("$.content.length()").isEqualTo(1)
                        .jsonPath("$.totalElements").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllOrdersCommand.class);
        verify(service).getAll(captor.capture());
        final var command = captor.getValue();
        assertThat(command.userId()).isEqualTo(userId);
        assertThat(command.pageable()).isNotNull();
    }

    @Test
    void get_returnsOkWithProductBody() {
        final var id = 1L;
        final var result = new OrderResult(id, 1L, List.of(1L));
        when(service.get(any())).thenReturn(result);

        client.get()
                .uri("/orders/%d".formatted(id))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$.id").isEqualTo(result.id())
                        .jsonPath("$.userId").isEqualTo(result.userId())
                        .jsonPath("$.orderItemIds[0]").isEqualTo(result.orderItemIds().getFirst());

        final var captor = ArgumentCaptor.forClass(GetOrderCommand.class);
        verify(service).get(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(service).delete(any());

        client.delete()
                .uri("/orders/1")
                .exchange()
                .expectStatus().isNoContent();

        final var captor = ArgumentCaptor.forClass(DeleteOrderCommand.class);
        verify(service).delete(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CartItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CreateCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.ReplaceCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.CreateCartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.ReplaceCartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.service.CartItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(CartItemController.class)
@AutoConfigureRestTestClient
class CartItemControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private CartItemService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void post_returnsCreatedWithLocationHeader() {
        when(service.create(any())).thenReturn(1L);

        final var dto = new CreateCartItemDto(1L, 1);
        client.post()
                .uri("/users/1/cart-items")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost/users/1/cart-items/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(CreateCartItemCommand.class);
        verify(service).create(captor.capture());
        final var command = captor.getValue();
        assertThat(command.userId()).isEqualTo(1L);
        assertThat(command.productId()).isEqualTo(dto.productId());
        assertThat(command.quantity()).isEqualTo(dto.quantity());
    }

    @Test
    void getAll_returnsOkWithListBody() {
        when(service.getAll(any())).thenReturn(List.of(new CartItemResult(1L, 1L, 1L, 1)));

        client.get()
                .uri("/users/1/cart-items")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$[0].id").isEqualTo(1L)
                        .jsonPath("$.length()").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllCartItemsCommand.class);
        verify(service).getAll(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(1L);
    }

    @Test
    void get_returnsOkWithCartItemBody() {
        when(service.get(any())).thenReturn(new CartItemResult(1L, 1L, 1L, 1));

        client.get()
                .uri("/users/1/cart-items/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.id").isEqualTo(1L);

        final var captor = ArgumentCaptor.forClass(GetCartItemCommand.class);
        verify(service).get(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }

    @Test
    void replace_returnsNoContentWithLocationHeader() {
        when(service.replace(any())).thenReturn(1L);

        final var dto = new ReplaceCartItemDto(1L, 1);
        client.put()
                .uri("/users/1/cart-items/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isNoContent()
                .expectHeader().location("http://localhost/users/1/cart-items/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(ReplaceCartItemCommand.class);
        verify(service).replace(captor.capture());
        final var command = captor.getValue();
        assertThat(command.id()).isEqualTo(1);
        assertThat(command.productId()).isEqualTo(dto.productId());
        assertThat(command.quantity()).isEqualTo(dto.quantity());
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(service).delete(any());

        client.delete()
                .uri("/users/1/cart-items/1")
                .exchange()
                .expectStatus().isNoContent();

        final var captor = ArgumentCaptor.forClass(DeleteCartItemCommand.class);
        verify(service).delete(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }

    @Test
    void deleteAll_returnsNoContent() {
        doNothing().when(service).deleteAll(any());

        client.delete()
                .uri("/users/1/cart-items")
                .exchange()
                .expectStatus().isNoContent();

        final var captor = ArgumentCaptor.forClass(DeleteAllCartItemsCommand.class);
        verify(service).deleteAll(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(1L);
    }
}

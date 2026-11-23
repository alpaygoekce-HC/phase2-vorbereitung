package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.CreateProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.DeleteProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllProductsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ProductResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ReplaceProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.CreateProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.ReplaceProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service.ProductService;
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

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest(ProductController.class)
@AutoConfigureRestTestClient
class ProductControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private ProductService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void post_returnsCreatedWithLocationHeader() {
        when(service.create(any())).thenReturn(1L);

        final var dto = new CreateProductDto(
                1L, "The Hobbit", Category.BOOKS, new BigDecimal("20"), 10, Visibility.VISIBLE
        );
        client.post()
                .uri("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost/products/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(CreateProductCommand.class);
        verify(service).create(captor.capture());
        final var command = captor.getValue();
        assertThat(command.name()).isEqualTo(dto.name());
        assertThat(command.category()).isEqualTo(dto.category());
        assertThat(command.price()).isEqualTo(dto.price());
        assertThat(command.stock()).isEqualTo(dto.stock());
        assertThat(command.visibility()).isEqualTo(dto.visibility());
    }

    @Test
    void getAll_returnsOkWithPageBody() {
        final var result = new ProductResult(
                1L,
                1L,
                "The Hobbit",
                Category.BOOKS,
                new BigDecimal("20"),
                new BigDecimal("20"),
                10,
                Visibility.VISIBLE
        );
        when(service.getAll(any())).thenReturn(new PageImpl<>(List.of(result)));

        client.get()
                .uri("/products?userId=%d&category=%s&visibility=%s"
                        .formatted(result.userId(), result.category(), result.visibility()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].id").isEqualTo(result.id())
                .jsonPath("$.content.length()").isEqualTo(1)
                .jsonPath("$.totalElements").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllProductsCommand.class);
        verify(service).getAll(captor.capture());
        final var command = captor.getValue();
        assertThat(command.userId()).isEqualTo(result.userId());
        assertThat(command.category()).isEqualTo(result.category());
        assertThat(command.visibility()).isEqualTo(result.visibility());
        assertThat(command.pageable()).isNotNull();
    }

    @Test
    void get_returnsOkWithProductBody() {
        when(service.get(any())).thenReturn(new ProductResult(
                1L,
                1L,
                "The Hobbit",
                Category.BOOKS,
                new BigDecimal("20"),
                new BigDecimal("20"),
                10,
                Visibility.VISIBLE
        ));

        client.get()
                .uri("/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.id").isEqualTo(1L);

        final var captor = ArgumentCaptor.forClass(GetProductCommand.class);
        verify(service).get(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }

    @Test
    void replace_returnsNoContentWithLocationHeader() {
        when(service.replace(any())).thenReturn(1L);

        final var dto = new ReplaceProductDto(
                "The Hobbit", Category.BOOKS, new BigDecimal("20"), 10, Visibility.VISIBLE
        );
        client.put()
                .uri("/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isNoContent()
                .expectHeader().location("http://localhost/products/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(ReplaceProductCommand.class);
        verify(service).replace(captor.capture());
        final var command = captor.getValue();
        assertThat(command.name()).isEqualTo(dto.name());
        assertThat(command.category()).isEqualTo(dto.category());
        assertThat(command.price()).isEqualTo(dto.price());
        assertThat(command.stock()).isEqualTo(dto.stock());
        assertThat(command.visibility()).isEqualTo(dto.visibility());
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(service).delete(any());

        client.delete()
                .uri("/products/1")
                .exchange()
                .expectStatus().isNoContent();

        final var captor = ArgumentCaptor.forClass(DeleteProductCommand.class);
        verify(service).delete(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }
}

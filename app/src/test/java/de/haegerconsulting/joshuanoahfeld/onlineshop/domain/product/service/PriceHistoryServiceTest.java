package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllPriceHistoryEntriesCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.PriceHistoryEntryResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.PriceHistoryRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriceHistoryServiceTest {

    @Mock
    private PriceHistoryRepository repository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private PriceHistoryService service;

    private Product product;

    @BeforeEach
    void setup() {
        product = TestFixtures.hobbit().id(1L).build();
    }

    @Test
    void getAll_existingProduct_returnsAllPriceHistoryEntries() {
        when(productRepository.existsById(product.id())).thenReturn(true);
        when(repository.findAll(any(Specification.class)))
                .thenReturn(List.of(new PriceHistoryEntry(product, product.price())));

        final var result = service.getAll(new GetAllPriceHistoryEntriesCommand(product.id(), 1));

        assertThat(result)
                .hasSize(1)
                .extracting(PriceHistoryEntryResult::price)
                .containsExactly(product.price());
    }

    @Test
    void getAll_productNotFound_throwsProductNotFoundException() {
        when(productRepository.existsById(product.id())).thenReturn(false);

        final var command = new GetAllPriceHistoryEntriesCommand(product.id(), 1);
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.getAll(command));
    }
}

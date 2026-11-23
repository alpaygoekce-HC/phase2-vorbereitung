package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.CreateProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.DeleteProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllProductsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ProductResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ReplaceProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.PriceHistoryRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepository repository;

    @Mock
    private PriceHistoryRepository priceHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private ProductService service;

    private User user;

    private Product product;
    
    @BeforeEach
    void setup() {
        user = TestFixtures.joshua().id(1L).build();
        product = TestFixtures.hobbit(user).id(1L).build();
    }

    @Test
    void create_validCommand_returnsCreatedProductId() {
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));
        when(repository.save(any(Product.class))).thenReturn(product);

        final var id = service.create(new CreateProductCommand(
                product.user().id(),
                product.name(),
                product.category(),
                product.price(),
                product.stock(),
                product.visibility()
        ));

        assertThat(id).isEqualTo(1L);
        final var captor = ArgumentCaptor.forClass(PriceHistoryEntry.class);
        verify(priceHistoryRepository).save(captor.capture());
        assertThat(captor.getValue()).satisfies(entry -> {
            assertThat(entry.product().id()).isEqualTo(id);
            assertThat(entry.price()).isEqualTo(product.price());
        });
    }

    @Test
    void create_userNotFound_throwsUserNotFoundException() {
        when(userRepository.findById(user.id())).thenReturn(Optional.empty());

        final var command = new CreateProductCommand(
                product.user().id(),
                product.name(),
                product.category(),
                product.price(),
                product.stock(),
                product.visibility()
        );
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void getAll_existingProducts_returnsAllProductResults() {
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(product)));

        final var result = service.getAll(new GetAllProductsCommand(
                null, null, null, null, Pageable.unpaged()
        )).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).satisfies(p -> {
            assertThat(p.id()).isEqualTo(product.id());
            assertThat(p.name()).isEqualTo(product.name());
            assertThat(p.category()).isEqualTo(product.category());
            assertThat(p.price()).isEqualTo(product.price());
            assertThat(p.stock()).isEqualTo(product.stock());
            assertThat(p.visibility()).isEqualTo(product.visibility());
        });
    }

    @Test
    void getAll_existingProductsWithFilters_returnsAllVisibleProductResults() {
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product)));

        final var result = service.getAll(new GetAllProductsCommand(
                product.user().id(), product.category(), product.visibility(), 0, Pageable.unpaged()
        ));

        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ProductResult::id)
                .containsExactly(product.id());
    }

    @Test
    void getAll_noProducts_returnsEmptyList() {
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        final var result = service.getAll(new GetAllProductsCommand(
                null, null, null, null, Pageable.unpaged()
        ));

        assertThat(result).isEmpty();
    }

    @Test
    void get_existingProduct_returnsProductResult() {
        when(repository.findById(product.id())).thenReturn(Optional.of(product));

        final var result = service.get(new GetProductCommand(product.id()));

        assertThat(result.id()).isEqualTo(product.id());
        assertThat(result.name()).isEqualTo(product.name());
        assertThat(result.category()).isEqualTo(product.category());
        assertThat(result.price()).isEqualTo(product.price());
        assertThat(result.stock()).isEqualTo(product.stock());
        assertThat(result.visibility()).isEqualTo(product.visibility());
    }

    @Test
    void get_productNotFound_throwsProductNotFoundException() {
        when(repository.findById(product.id())).thenReturn(Optional.empty());

        final var command = new GetProductCommand(product.id());
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.get(command));
    }

    @Test
    void replace_existingProduct_replacesProduct() {
        when(repository.findById(product.id())).thenReturn(Optional.of(product));

        final var command = new ReplaceProductCommand(
                product.id(),
                "Hobbit",
                product.category(),
                product.price(),
                product.stock(),
                product.visibility()
        );
        service.replace(command);

        assertThat(product.name()).isEqualTo(command.name());
        assertThat(product.price()).isEqualTo(command.price());
        assertThat(product.category()).isEqualTo(command.category());
        assertThat(product.visibility()).isEqualTo(command.visibility());
        assertThat(product.stock()).isEqualTo(command.stock());
    }

    @Test
    void replace_updatedPrice_updatesPriceHistory() {
        when(repository.findById(product.id())).thenReturn(Optional.of(product));

        final var command = new ReplaceProductCommand(
                product.id(),
                product.name(),
                product.category(),
                product.price().add(BigDecimal.ONE),
                product.stock(),
                product.visibility()
        );
        service.replace(command);

        assertThat(product.price()).isEqualTo(command.price());
        assertThat(product.originalPrice()).isEqualTo(command.price().subtract(BigDecimal.ONE));
        final var captor = ArgumentCaptor.forClass(PriceHistoryEntry.class);
        verify(priceHistoryRepository).save(captor.capture());
        assertThat(captor.getValue()).satisfies(entry -> {
            assertThat(entry.product().id()).isEqualTo(product.id());
            assertThat(entry.price()).isEqualTo(command.price());
        });
    }

    @Test
    void replace_productNotFound_throwsProductNotFoundException() {
        when(repository.findById(product.id())).thenReturn(Optional.empty());

        final var command = new ReplaceProductCommand(
                product.id(),
                product.name(),
                product.category(),
                product.price(),
                product.stock(),
                product.visibility()
        );
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void delete_existingProduct_deletesProduct() {
        when(repository.existsById(product.id())).thenReturn(true);

        service.delete(new DeleteProductCommand(product.id()));

        verify(cartItemRepository).deleteAllByProductId(product.id());
        verify(orderItemRepository).detachProductByProductId(product.id());
        verify(priceHistoryRepository).deleteAllByProductId(product.id());
        verify(repository).deleteById(product.id());
    }

    @Test
    void delete_productNotFound_throwsProductNotFoundException() {
        when(repository.existsById(product.id())).thenReturn(false);

        final var command = new DeleteProductCommand(product.id());
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.delete(command));
    }
}

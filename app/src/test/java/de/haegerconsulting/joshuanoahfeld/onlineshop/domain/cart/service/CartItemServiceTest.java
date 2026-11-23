package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CreateCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.ReplaceCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.CartItemAlreadyExistsException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.CartItemNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.InsufficientStockException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model.CartItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartItemServiceTest {

    @Mock
    private CartItemRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartItemService service;

    private User user;

    private Product product;

    private CartItem cartItem;

    @BeforeEach
    void setup() {
        user = TestFixtures.joshua().id(1L).build();
        product = TestFixtures.hobbit().id(1L).build();
        cartItem = new CartItem(user, product, 1);
        cartItem.id(1L);
    }

    @Test
    void create_validCommand_returnsCreatedCartItemId() {
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.id())).thenReturn(Optional.of(product));
        when(repository.existsByUserIdAndProductId(user.id(), product.id())).thenReturn(false);
        when(repository.save(any(CartItem.class))).thenReturn(cartItem);

        assertThat(service.create(new CreateCartItemCommand(user.id(), product.id(), 1)))
                .isEqualTo(cartItem.id());
    }

    @Test
    void create_userNotFound_throwsUserNotFoundException() {
        when(userRepository.findById(user.id())).thenReturn(Optional.empty());

        final var command = new CreateCartItemCommand(user.id(), product.id(), 1);
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_productNotFound_throwsProductNotFoundException() {
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.id())).thenReturn(Optional.empty());

        final var command = new CreateCartItemCommand(user.id(), product.id(), 1);
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_cartItemAlreadyExists_throwsCartItemAlreadyExistsException() {
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.id())).thenReturn(Optional.of(product));
        when(repository.existsByUserIdAndProductId(user.id(), product.id())).thenReturn(true);

        final var command = new CreateCartItemCommand(user.id(), product.id(), 1);
        assertThatExceptionOfType(CartItemAlreadyExistsException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_insufficientStock_throwsInsufficientStockException() {
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.id())).thenReturn(Optional.of(product));

        final var command = new CreateCartItemCommand(user.id(), product.id(), product.stock() + 1);
        assertThatExceptionOfType(InsufficientStockException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void getAll_userWithCartItems_returnsAllCartItemResults() {
        when(userRepository.existsById(user.id())).thenReturn(true);
        when(repository.findAllByUserId(user.id())).thenReturn(List.of(cartItem));

        final var result = service.getAll(new GetAllCartItemsCommand(user.id()));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).satisfies(i -> {
            assertThat(i.id()).isEqualTo(cartItem.id());
            assertThat(i.userId()).isEqualTo(cartItem.user().id());
            assertThat(i.productId()).isEqualTo(cartItem.product().id());
            assertThat(i.quantity()).isEqualTo(cartItem.quantity());
        });
    }

    @Test
    void getAll_userWithNoCartItems_returnsEmptyList() {
        when(userRepository.existsById(user.id())).thenReturn(true);
        when(repository.findAllByUserId(user.id())).thenReturn(List.of());

        assertThat(service.getAll(new GetAllCartItemsCommand(user.id()))).isEmpty();
    }

    @Test
    void getAll_userNotFound_throwsUserNotFoundException() {
        when(userRepository.existsById(user.id())).thenReturn(false);

        final var command = new GetAllCartItemsCommand(user.id());
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.getAll(command));
    }

    @Test
    void get_existingCartItem_returnsCartItemResult() {
        when(repository.findById(cartItem.id())).thenReturn(Optional.of(cartItem));

        final var result = service.get(new GetCartItemCommand(cartItem.id()));

        assertThat(result.id()).isEqualTo(cartItem.id());
        assertThat(result.userId()).isEqualTo(cartItem.user().id());
        assertThat(result.productId()).isEqualTo(cartItem.product().id());
        assertThat(result.quantity()).isEqualTo(cartItem.quantity());
    }

    @Test
    void get_cartItemNotFound_throwsCartItemNotFoundException() {
        when(repository.findById(cartItem.id())).thenReturn(Optional.empty());

        final var command = new GetCartItemCommand(cartItem.id());
        assertThatExceptionOfType(CartItemNotFoundException.class)
                .isThrownBy(() -> service.get(command));
    }

    @Test
    void replace_existingCartItem_replacesCartItem() {
        final var id = cartItem.id();
        final var productId = product.id();
        when(repository.findById(id)).thenReturn(Optional.of(cartItem));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        final var command = new ReplaceCartItemCommand(id, productId, 2);
        service.replace(command);

        assertThat(cartItem.product().id()).isEqualTo(command.productId());
        assertThat(cartItem.quantity()).isEqualTo(command.quantity());
    }

    @Test
    void replace_cartItemNotFound_throwsCartItemNotFoundException() {
        when(repository.findById(cartItem.id())).thenReturn(Optional.empty());

        final var command = new ReplaceCartItemCommand(cartItem.id(), product.id(), cartItem.quantity());
        assertThatExceptionOfType(CartItemNotFoundException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void replace_productNotFound_throwsProductNotFoundException() {
        when(repository.findById(cartItem.id())).thenReturn(Optional.of(cartItem));
        when(productRepository.findById(product.id())).thenReturn(Optional.empty());

        final var command = new ReplaceCartItemCommand(cartItem.id(), product.id(), cartItem.quantity());
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void replace_cartItemAlreadyExists_throwsCartItemAlreadyExistsException() {
        final var phone = TestFixtures.phone(user).id(2L).build();
        final var phoneId = phone.id();
        when(repository.findById(cartItem.id())).thenReturn(Optional.of(cartItem));
        when(productRepository.findById(phoneId)).thenReturn(Optional.of(phone));
        when(repository.existsByUserIdAndProductId(user.id(), phoneId)).thenReturn(true);

        final var command = new ReplaceCartItemCommand(user.id(), phoneId, 1);
        assertThatExceptionOfType(CartItemAlreadyExistsException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void replace_insufficientStock_throwsInsufficientStockException() {
        when(repository.findById(cartItem.id())).thenReturn(Optional.of(cartItem));
        when(productRepository.findById(product.id())).thenReturn(Optional.of(product));

        final var command = new ReplaceCartItemCommand(user.id(), product.id(), product.stock() + 1);
        assertThatExceptionOfType(InsufficientStockException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void delete_existingCartItem_deletesCartItem() {
        when(repository.existsById(cartItem.id())).thenReturn(true);

        service.delete(new DeleteCartItemCommand(cartItem.id()));

        verify(repository).deleteById(cartItem.id());
    }

    @Test
    void delete_cartItemNotFound_throwsCartItemNotFoundException() {
        when(repository.existsById(cartItem.id())).thenReturn(false);

        final var command = new DeleteCartItemCommand(cartItem.id());
        assertThatExceptionOfType(CartItemNotFoundException.class)
                .isThrownBy(() -> service.delete(command));
    }

    @Test
    void deleteAll_userWithCartItems_deletesAllCartItems() {
        when(userRepository.existsById(user.id())).thenReturn(true);

        service.deleteAll(new DeleteAllCartItemsCommand(user.id()));

        verify(repository).deleteAllByUserId(user.id());
    }

    @Test
    void deleteAll_userNotFound_throwsUserNotFoundException() {
        when(userRepository.existsById(user.id())).thenReturn(false);

        final var command = new DeleteAllCartItemsCommand(user.id());
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.deleteAll(command));
    }
}

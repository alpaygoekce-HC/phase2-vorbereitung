package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.InsufficientStockException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model.CartItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.CreateOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.DeleteOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrdersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.EmptyCartException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService service;

    private User user;

    private Product product;

    private CartItem cartItem;

    private Order order;

    private OrderItem orderItem;

    @BeforeEach
    void setup() {
        user = TestFixtures.joshua().id(1L).build();
        product = TestFixtures.hobbit().id(1L).build();
        cartItem = new CartItem(user, product, 1);
        cartItem.id(1L);
        order = new Order(user);
        order.id(1L);
        orderItem = new OrderItem(order, product, 1);
        orderItem.id(1L);
        order.items(List.of(orderItem));
    }

    @Test
    void create_validCommand_returnsCreatedOrderId() {
        final var userId = user.id();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findAllByUserId(userId)).thenReturn(List.of(cartItem));
        when(repository.save(any(Order.class))).thenReturn(order);
        when(productRepository.decrementStockById(product.id(), cartItem.quantity())).thenReturn(1);

        assertThat(service.create(new CreateOrderCommand(userId))).isEqualTo(order.id());
    }

    @Test
    void create_userNotFound_throwsUserNotFoundException() {
        final var userId = user.id();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        final var command = new CreateOrderCommand(userId);
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_userWithEmptyCart_throwsEmptyCartException() {
        final var userId = user.id();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findAllByUserId(userId)).thenReturn(List.of());

        final var command = new CreateOrderCommand(userId);
        assertThatExceptionOfType(EmptyCartException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_insufficientStock_throwsInsufficientStockException() {
        final var userId = user.id();
        final var productId = product.id();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findAllByUserId(userId)).thenReturn(List.of(cartItem));
        when(productRepository.decrementStockById(productId, cartItem.quantity())).thenReturn(0);
        when(productRepository.findStockById(productId)).thenReturn(Optional.of(1));

        final var command = new CreateOrderCommand(userId);
        assertThatExceptionOfType(InsufficientStockException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void create_productNotFound_throwsProductNotFoundException() {
        final var userId = user.id();
        final var productId = product.id();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findAllByUserId(userId)).thenReturn(List.of(cartItem));
        when(productRepository.decrementStockById(productId, cartItem.quantity())).thenReturn(0);
        when(productRepository.findStockById(productId)).thenReturn(Optional.empty());

        final var command = new CreateOrderCommand(userId);
        assertThatExceptionOfType(ProductNotFoundException.class)
                .isThrownBy(() -> service.create(command));
    }

    @Test
    void getAll_withoutUserId_returnsAllOrderResults() {
        final var pageable = Pageable.unpaged();
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(order)));

        final var result = service.getAll(new GetAllOrdersCommand(null, pageable)).getContent();
        assertThat(result).hasSize(1);
        final var item = result.getFirst();
        assertThat(item.id()).isEqualTo(order.id());
        assertThat(item.userId()).isEqualTo(user.id());
        assertThat(item.orderItemIds()).containsExactly(orderItem.id());
    }

    @Test
    void getAll_userWithOrders_returnsAllOrderResults() {
        final var userId = user.id();
        final var pageable = Pageable.unpaged();
        when(userRepository.existsById(userId)).thenReturn(true);
        when(repository.findAllByUserId(userId, pageable))
                .thenReturn(new PageImpl<>(List.of(order)));

        final var result = service.getAll(new GetAllOrdersCommand(userId, pageable)).getContent();
        assertThat(result).hasSize(1);
        final var item = result.getFirst();
        assertThat(item.id()).isEqualTo(order.id());
        assertThat(item.userId()).isEqualTo(userId);
        assertThat(item.orderItemIds()).containsExactly(orderItem.id());
    }

    @Test
    void getAll_userNotFound_throwsUserNotFoundException() {
        final var userId = user.id();
        when(userRepository.existsById(userId)).thenReturn(false);

        final var command = new GetAllOrdersCommand(userId, Pageable.unpaged());
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.getAll(command));
    }

    @Test
    void get_existingOrder_returnsOrderResult() {
        final var orderId = order.id();
        when(repository.findById(orderId)).thenReturn(Optional.of(order));

        final var result = service.get(new GetOrderCommand(orderId));
        assertThat(result.id()).isEqualTo(orderId);
        assertThat(result.userId()).isEqualTo(user.id());
        assertThat(result.orderItemIds()).containsExactly(orderItem.id());
    }

    @Test
    void get_orderNotFound_throwsOrderNotFoundException() {
        final var orderId = order.id();
        when(repository.findById(orderId)).thenReturn(Optional.empty());

        final var command = new GetOrderCommand(orderId);
        assertThatExceptionOfType(OrderNotFoundException.class)
                .isThrownBy(() -> service.get(command));
    }

    @Test
    void delete_existingOrder_deletesOrder() {
        final var orderId = order.id();
        when(repository.existsById(orderId)).thenReturn(true);

        service.delete(new DeleteOrderCommand(orderId));

        verify(repository).deleteById(orderId);
    }

    @Test
    void delete_orderNotFound_throwsOrderNotFoundException() {
        final var orderId = order.id();
        when(repository.existsById(orderId)).thenReturn(false);

        final var command = new DeleteOrderCommand(orderId);
        assertThatExceptionOfType(OrderNotFoundException.class)
                .isThrownBy(() -> service.delete(command));
    }
}

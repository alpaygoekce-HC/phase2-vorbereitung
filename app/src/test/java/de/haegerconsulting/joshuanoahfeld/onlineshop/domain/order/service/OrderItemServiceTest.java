package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrderItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderItemNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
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
class OrderItemServiceTest {

    @Mock
    private OrderItemRepository repository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderItemService service;

    private Order order;
    private OrderItem orderItem;

    @BeforeEach
    void setup() {
        final var user = TestFixtures.joshua().id(1L).build();
        final var product = TestFixtures.hobbit().id(1L).build();
        order = new Order(user);
        order.id(1L);
        orderItem = new OrderItem(order, product, 10);
        orderItem.id(1L);
    }

    @Test
    void getAll_orderWithOrderItems_returnsAllOrderItemResults() {
        when(orderRepository.existsById(order.id())).thenReturn(true);
        when(repository.findAllByOrderId(order.id())).thenReturn(List.of(orderItem));

        final var result = service.getAll(new GetAllOrderItemsCommand(order.id()));
        assertThat(result).hasSize(1);
        final var item = result.getFirst();
        assertThat(item.id()).isEqualTo(orderItem.id());
        assertThat(item.orderId()).isEqualTo(orderItem.order().id());
        assertThat(item.productId()).isEqualTo(orderItem.product().id());
        assertThat(item.quantity()).isEqualTo(orderItem.quantity());
    }

    @Test
    void getAll_userWithNoCartItems_returnsEmptyList() {
        when(orderRepository.existsById(order.id())).thenReturn(true);
        when(repository.findAllByOrderId(order.id())).thenReturn(List.of());

        assertThat(service.getAll(new GetAllOrderItemsCommand(order.id()))).isEmpty();
    }

    @Test
    void getAll_orderNotFound_throwsOrderNotFoundException() {
        when(orderRepository.existsById(order.id())).thenReturn(false);

        final var command = new GetAllOrderItemsCommand(order.id());
        assertThatExceptionOfType(OrderNotFoundException.class)
                .isThrownBy(() -> service.getAll(command));
    }

    @Test
    void get_existingOrderItem_returnsOrderItemResult() {
        when(repository.findById(orderItem.id())).thenReturn(Optional.of(orderItem));

        final var result = service.get(new GetOrderItemCommand(orderItem.id()));

        assertThat(result.id()).isEqualTo(orderItem.id());
        assertThat(result.orderId()).isEqualTo(orderItem.order().id());
        assertThat(result.productId()).isEqualTo(orderItem.product().id());
        assertThat(result.quantity()).isEqualTo(orderItem.quantity());
    }

    @Test
    void get_orderItemNotFound_throwsOrderItemNotFoundException() {
        when(repository.findById(orderItem.id())).thenReturn(Optional.empty());

        final var command = new GetOrderItemCommand(orderItem.id());
        assertThatExceptionOfType(OrderItemNotFoundException.class)
                .isThrownBy(() -> service.get(command));
    }
}

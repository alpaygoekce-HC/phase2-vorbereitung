package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrderItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderItemNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * A service for order items.
 */
@Service
@Validated
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository repository;

    private final OrderRepository orderRepository;

    /**
     * Returns all order items.
     *
     * @param command the get-all command
     * @return a list of all order item results
     * @throws OrderNotFoundException if the order does not exist
     */
    @Transactional(readOnly = true)
    public List<OrderItemResult> getAll(@Valid final GetAllOrderItemsCommand command) {
        final var orderId = command.orderId();
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException(orderId);
        }
        return repository.findAllByOrderId(orderId).stream().map(this::fromEntityToResult).toList();
    }

    /**
     * Returns an order item.
     *
     * @param command the get command
     * @return an order item result
     * @throws OrderItemNotFoundException if the order item does not exist
     */
    @Transactional(readOnly = true)
    public OrderItemResult get(@Valid final GetOrderItemCommand command) {
        final var id = command.id();
        return fromEntityToResult(repository.findById(id)
                .orElseThrow(() -> new OrderItemNotFoundException(id)));
    }

    private OrderItemResult fromEntityToResult(final OrderItem entity) {
        final var product = entity.product();
        return new OrderItemResult(
                entity.id(),
                entity.order().id(),
                product == null ? null : product.id(),
                entity.quantity()
        );
    }
}

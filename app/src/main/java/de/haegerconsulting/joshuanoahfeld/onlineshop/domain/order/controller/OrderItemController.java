package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrderItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.OrderItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service.OrderItemService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A controller for order items.
 */
@RestController
@RequestMapping("/orders/{orderId}/items")
@RequiredArgsConstructor
public final class OrderItemController implements OrderItemApi {

    private final OrderItemService service;

    /**
     * Returns all order items.
     *
     * @param orderId the order id
     * @return an ok response with a list of order items
     */
    @GetMapping
    public ResponseEntity<List<OrderItemDto>> getAll(@PathVariable @Min(1) final Long orderId) {
        return ResponseEntity.ok(service.getAll(new GetAllOrderItemsCommand(orderId))
                .stream().map(this::fromResultToDto).toList());
    }

    /**
     * Returns an order item.
     *
     * @param id the id
     * @return an ok response with the order item
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderItemDto> get(
            @PathVariable @Min(1) final Long orderId,
            @PathVariable @Min(1) final Long id
    ) {
        return ResponseEntity.ok(fromResultToDto(service.get(new GetOrderItemCommand(id))));
    }

    private OrderItemDto fromResultToDto(final OrderItemResult result) {
        return new OrderItemDto(result.id(), result.orderId(), result.productId(), result.quantity());
    }
}

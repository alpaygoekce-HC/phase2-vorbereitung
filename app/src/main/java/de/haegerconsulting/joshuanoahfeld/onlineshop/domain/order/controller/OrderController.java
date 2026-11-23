package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.CreateOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.DeleteOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrdersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.CreateOrderDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.OrderDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * A controller for orders.
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public final class OrderController implements OrderApi {

    private final OrderService service;

    /**
     * Creates a new order.
     *
     * @param dto the order data
     * @return a created response with a location header
     */
    @PostMapping
    @Override
    public ResponseEntity<Void> create(@Valid @RequestBody final CreateOrderDto dto) {
        final var id = service.create(new CreateOrderCommand(dto.userId()));
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(id).toUri()
        ).build();
    }

    /**
     * Returns all orders.
     *
     * @param userId the user id
     * @param pageable the pagination parameters
     * @return an ok response with a page of orders
     */
    @GetMapping
    @Override
    public ResponseEntity<Page<OrderDto>> getAll(
            @Nullable @RequestParam(required = false) @Min(1) final Long userId,
            final Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(new GetAllOrdersCommand(userId, pageable))
                .map(this::fromResultToDto));
    }

    /**
     * Returns an order.
     *
     * @param id the id
     * @return an ok response with the order
     */
    @GetMapping("/{id}")
    @Override
    public ResponseEntity<OrderDto> get(@PathVariable @Min(1) final Long id) {
        return ResponseEntity.ok(fromResultToDto(service.get(new GetOrderCommand(id))));
    }

    /**
     * Deletes an order.
     *
     * @param id the id
     * @return a no-content response
     */
    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable @Min(1) final Long id) {
        service.delete(new DeleteOrderCommand(id));
        return ResponseEntity.noContent().build();
    }

    private OrderDto fromResultToDto(final OrderResult result) {
        return new OrderDto(result.id(), result.userId(), result.orderItemIds());
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CartItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CreateCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.ReplaceCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.CartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.CreateCartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.ReplaceCartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.service.CartItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * A controller for cart items.
 */
@RestController
@RequestMapping("/users/{userId}/cart-items")
@RequiredArgsConstructor
public final class CartItemController implements CartItemApi {

    private final CartItemService service;

    /**
     * Creates a new cart item.
     *
     * @param userId the user id
     * @param dto the cart item data
     * @return a created response with a location header
     */
    @PostMapping
    public ResponseEntity<Void> create(
            @PathVariable @Min(1) final Long userId,
            @Valid @RequestBody final CreateCartItemDto dto
    ) {
        final var id = service.create(new CreateCartItemCommand(
                userId, dto.productId(), dto.quantity()
        ));
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(id).toUri()
        ).build();
    }

    /**
     * Returns all cart items.
     *
     * @param userId the user id
     * @return an ok response with a list of cart items
     */
    @GetMapping
    public ResponseEntity<List<CartItemDto>> getAll(@PathVariable @Min(1) final Long userId) {
        return ResponseEntity.ok(service.getAll(new GetAllCartItemsCommand(userId))
                .stream().map(this::fromResultToDto).toList());
    }

    /**
     * Returns a cart item.
     *
     * @param id the id
     * @return an ok response with the cart item
     */
    @GetMapping("/{id}")
    public ResponseEntity<CartItemDto> get(
            @PathVariable @Min(1) final Long userId,
            @PathVariable @Min(1) final Long id
    ) {
        return ResponseEntity.ok(fromResultToDto(service.get(new GetCartItemCommand(id))));
    }

    /**
     * Replaces a cart item.
     *
     * @param id the id
     * @param dto the cart item data
     * @return a no-content response with a location header
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> replace(
            @PathVariable @Min(1) final Long userId,
            @PathVariable @Min(1) final Long id,
            @Valid @RequestBody final ReplaceCartItemDto dto
    ) {
        service.replace(new ReplaceCartItemCommand(id, dto.productId(), dto.quantity()));
        return ResponseEntity.noContent()
                .location(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).build();
    }

    /**
     * Deletes a cart item.
     *
     * @param id the id
     * @return a no-content response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @Min(1) final Long userId,
            @PathVariable @Min(1) final Long id
    ) {
        service.delete(new DeleteCartItemCommand(id));
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes all cart items.
     *
     * @param userId the user id
     * @return a no-content response
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteAll(@PathVariable @Min(1) final Long userId) {
        service.deleteAll(new DeleteAllCartItemsCommand(userId));
        return ResponseEntity.noContent().build();
    }

    private CartItemDto fromResultToDto(final CartItemResult result) {
        return new CartItemDto(result.id(), result.userId(), result.productId(), result.quantity());
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command;

/**
 * A result for getting a cart item.
 *
 * @param id the value for the {@code id} component
 * @param userId the value for the {@code userId} component
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
public record CartItemResult(Long id, Long userId, Long productId, Integer quantity) { }

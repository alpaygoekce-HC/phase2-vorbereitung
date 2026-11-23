package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import org.jspecify.annotations.Nullable;

/**
 * A result for getting an order item.
 *
 * @param id the value for the {@code id} component
 * @param orderId the value for the {@code orderId} component
 * @param productId the value for the {@code productId} component
 * @param quantity the value for the {@code quantity} component
 */
public record OrderItemResult(Long id, Long orderId, @Nullable Long productId, Integer quantity) { }

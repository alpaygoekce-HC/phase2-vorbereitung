package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting all order items.
 *
 * @param orderId the value for the {@code orderId} component
 */
public record GetAllOrderItemsCommand(@NotNull @Min(1) Long orderId) { }

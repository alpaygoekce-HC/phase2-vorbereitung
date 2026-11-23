package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for creating an order.
 *
 * @param userId the value for the {@code userId} component
 */
public record CreateOrderCommand(@NotNull @Min(1) Long userId) { }

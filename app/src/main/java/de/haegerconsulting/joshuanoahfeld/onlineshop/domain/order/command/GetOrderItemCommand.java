package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting an order item.
 *
 * @param id the value for the {@code id} component
 */
public record GetOrderItemCommand(@NotNull @Min(1) Long id) { }

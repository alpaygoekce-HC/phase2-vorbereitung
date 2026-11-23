package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for deleting an order.
 *
 * @param id the value for the {@code id} component
 */
public record DeleteOrderCommand(@NotNull @Min(1) Long id) { }

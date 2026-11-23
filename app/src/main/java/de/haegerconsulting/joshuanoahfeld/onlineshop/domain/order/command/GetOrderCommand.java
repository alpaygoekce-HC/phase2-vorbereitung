package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting an order.
 *
 * @param id the vale for the {@code id} component
 */
public record GetOrderCommand(@NotNull @Min(1) Long id) { }

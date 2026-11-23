package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting a cart item.
 *
 * @param id the value for the {@code id} component
 */
public record GetCartItemCommand(@NotNull @Min(1) Long id) { }

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting a product.
 *
 * @param id the value for the {@code id} component
 */
public record GetProductCommand(@NotNull @Min(1) Long id) { }

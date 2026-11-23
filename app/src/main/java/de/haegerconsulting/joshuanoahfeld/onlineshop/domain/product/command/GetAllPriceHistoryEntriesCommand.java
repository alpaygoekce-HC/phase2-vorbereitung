package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

/**
 * A command for getting all price history entries.
 *
 * @param productId the value for the {@code productId} component
 * @param days the value for the {@code days} component
 */
public record GetAllPriceHistoryEntriesCommand(
        @NotNull @Min(1) Long productId,
        @Nullable @Min(1) Integer days
) { }

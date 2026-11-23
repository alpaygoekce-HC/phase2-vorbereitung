package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A result for getting a price history.
 *
 * @param id the value for the {@code id} component
 * @param productId the value for the {@code productId} component
 * @param price the value for the {@code price} component
 * @param createdAt the value for the {@code createdAt} component
 */
public record PriceHistoryEntryResult(
        Long id,
        Long productId,
        BigDecimal price,
        Instant createdAt
) { }

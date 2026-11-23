package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A data transfer object for a price history entry.
 *
 * @param id the value for the {@code id} component
 * @param productId the value for the {@code productId} component
 * @param price the value for the {@code price} component
 * @param createdAt the value for the {@code createdAt} component
 */
@Schema(description = "A record of a product's price at a point in time")
public record PriceHistoryEntryDto(
        @Schema(description = "The unique identifier of the price history entry", example = "1")
        Long id,
        @Schema(description = "The id of the this entry belongs to", example = "1")
        Long productId,
        @Schema(description = "The price of the product at this point in time", example = "20.00")
        BigDecimal price,
        @Schema(
                description = "The point in time this price became effective",
                example = "2026-06-15T09:00:00Z"
        )
        Instant createdAt
) { }

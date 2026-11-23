package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A data transfer object for an order.
 *
 * @param id the value for the {@code id} component
 * @param userId the value for the {@code userId} component
 * @param orderItemIds the value for the {@code orderItemIds} component
 */
@Schema(description = "An order")
public record OrderDto(
        @Schema(description = "The unique identifier of the order", example = "1")
        Long id,
        @Schema(
                description = "The id of the user who placed the order, or null if the order has "
                        + "since been deleted",
                example = "1"
        )
        @Nullable Long userId,
        @Schema(description = "The ids of the order items belonging to this order")
        List<Long> orderItemIds
) { }

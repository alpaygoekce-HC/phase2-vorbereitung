package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A data transfer object for creating an order.
 *
 * @param userId the value for the {@code userId} component
 */
@Schema(description = "Data required to create a new order")
public record CreateOrderDto(
        @Schema(description = "The id of the user who placed the order", example = "1")
        @NotNull @Min(1) Long userId
) { }

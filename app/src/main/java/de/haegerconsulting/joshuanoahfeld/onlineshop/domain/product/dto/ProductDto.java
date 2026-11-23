package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

/**
 * A data transfer object for a product.
 *
 * @param id the value for the {@code id} component
 * @param userId the value for the {@code userId} component
 * @param name the value for the {@code name} component
 * @param category the value for the {@code category} component
 * @param price the value for the {@code price} component
 * @param originalPrice the value for the {@code originalPrice} component
 * @param stock the value for the {@code stock} component
 * @param visibility the value for the {@code visibility} component
 */
@Schema(description = "A product")
public record ProductDto(
        @Schema(description = "The unique identifier of the product", example = "1")
        Long id,
        @Schema(description = "The id of the user who owns the product", example = "1")
        @Nullable Long userId,
        @Schema(description = "The display name of the product", example = "The Hobbit")
        String name,
        @Schema(description = "The category the product belongs to", example = "BOOKS")
        Category category,
        @Schema(description = "The current price of the product", example = "20.00")
        BigDecimal price,
        @Schema(
                description = "The original (first recorded) price of the product of the product, "
                        + "used as the baseline for discount calculations",
                example = "20.00"
        )
        BigDecimal originalPrice,
        @Schema(description = "The current stock quantity", example = "10")
        Integer stock,
        @Schema(description = "The current visibility of the product", example = "VISIBLE")
        Visibility visibility
) { }

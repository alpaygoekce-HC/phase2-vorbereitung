package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * A data transfer object for creating a product.
 *
 * @param userId the value for the {@code userId} component
 * @param name the value for the {@code name} component
 * @param category the value for the {@code category} component
 * @param price the value for the {@code price} component
 * @param stock the value for the {@code stock} component
 * @param visibility the value for the {@code visibility} component
 */
@Schema(description = "Data required to create a new product")
public record CreateProductDto(
        @Schema(description = "The id of the user who owns the product", example = "1")
        @NotNull @Min(1) Long userId,
        @Schema(description = "The display name of the product", example = "The Hobbit")
        @NotBlank @Size(max = 100) String name,
        @Schema(description = "The category the product belongs to", example = "BOOKS")
        @NotNull Category category,
        @Schema(description = "The initial price of the product", example = "20.00")
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @Schema(description = "The initial stock quantity", example = "10")
        @NotNull @Min(0) Integer stock,
        @Schema(description = "The initial visibility of the product", example = "VISIBLE")
        @NotNull Visibility visibility
) { }

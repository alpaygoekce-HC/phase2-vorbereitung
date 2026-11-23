package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * A command for creating a product.
 *
 * @param userId the value for the {@code userId} component
 * @param name the value for the {@code name} component
 * @param category the value for the {@code category} component
 * @param price the value for the {@code price} component
 * @param stock the value for the {@code stock} component
 * @param visibility the value for the {@code visibility} component
 */
public record CreateProductCommand(
        @NotNull @Min(1) Long userId,
        @NotBlank @Size(max = 100) String name,
        @NotNull Category category,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull @Min(0) Integer stock,
        @NotNull Visibility visibility
) { }

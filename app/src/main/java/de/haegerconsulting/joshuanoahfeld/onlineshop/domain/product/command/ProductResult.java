package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

/**
 * A result for getting a product.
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
public record ProductResult(
        Long id,
        @Nullable Long userId,
        String name,
        Category category,
        BigDecimal price,
        BigDecimal originalPrice,
        Integer stock,
        Visibility visibility
) { }

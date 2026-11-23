package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;

/**
 * A command for getting a paginated list of products.
 *
 * @param userId the value for the {@code userId} component
 * @param category the value for the {@code category} component
 * @param visibility the value for the {@code visibility} component
 * @param discount the value for the {@code discount} component
 * @param pageable the value for the {@code pageable} component
 */
public record GetAllProductsCommand(
        @Nullable @Min(1) Long userId,
        @Nullable Category category,
        @Nullable Visibility visibility,
        @Nullable @Range(min = 0, max = 100) Integer discount,
        @NotNull Pageable pageable
) { }

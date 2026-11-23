package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import lombok.experimental.UtilityClass;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * A class for product specifications.
 */
@UtilityClass
public class ProductSpecifications {

    /**
     * Returns a specification that filters products by user id if not null.
     *
     * @param userId the user id
     * @return a specification that filters products by user id if not null
     */
    public Specification<Product> hasUserId(@Nullable final Long userId) {
        return (root, _, cb) -> userId == null ? null
                : cb.equal(root.get("user").get("id"), userId);
    }

    /**
     * Returns a specification that filters products by category if not null.
     *
     * @param category the category
     * @return a specification that filters products by category if not null
     */
    public Specification<Product> hasCategory(@Nullable final Category category) {
        return (root, _, cb) -> category == null ? null
                : cb.equal(root.get("category"), category);
    }

    /**
     * Returns a specification that filters products by visibility if not null.
     *
     * @param visibility the visibility
     * @return a specification that filters products by visibility if not null
     */
    public Specification<Product> hasVisibility(@Nullable final Visibility visibility) {
        return (root, _, cb) -> visibility == null ? null
                : cb.equal(root.get("visibility"), visibility);
    }

    /**
     * Returns a specification that filters products by discount if not null.
     *
     * @param discount the discount
     * @return a specification that filters products by discount if not null
     */
    public Specification<Product> hasDiscount(@Nullable final Integer discount) {
        return (root, _, cb) -> {
            if (discount == null) {
                return null;
            }
            final var price = root.get("price").as(BigDecimal.class);
            final var originalPrice = root.get("originalPrice").as(BigDecimal.class);
            // (x - y) * 100 / x >= d <=> (x - y) * 100 >= d * x
            return cb.greaterThanOrEqualTo(
                    cb.prod(cb.diff(originalPrice, price), BigDecimal.valueOf(100)),
                    cb.prod(BigDecimal.valueOf(discount), originalPrice)
            );
        };
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import lombok.experimental.UtilityClass;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * A class for price history specifications.
 */
@UtilityClass
public class PriceHistorySpecifications {

    /**
     * Returns a specification that filters price history entries by product id.
     *
     * @param productId the product id
     * @return a specification that filters price history entries by product id
     */
    public Specification<PriceHistoryEntry> hasProductId(final Long productId) {
        return (root, _, cb) -> cb.equal(root.get("product").get("id"), productId);
    }

    /**
     * Returns a specification that filters price history entries to those created with in the last
     * {@code daysAgo} days if not null.
     *
     * @param days the number of days to look back
     * @return a specification that filters price history entries by createdAt if not null
     */
    public Specification<PriceHistoryEntry> wasCreatedWithinDays(@Nullable final Integer days) {
        return (root, _, cb) -> days == null ? null
                : cb.greaterThanOrEqualTo(
                        root.get("createdAt"),
                        Instant.now().minus(days, ChronoUnit.DAYS)
                );
    }
}

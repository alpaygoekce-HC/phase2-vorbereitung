package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * A repository for price history entries.
 */
public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntry, Long>,
        JpaSpecificationExecutor<PriceHistoryEntry> {

    /**
     * Returns all price history entries for a product.
     *
     * @param productId the product id
     * @return a list of price history entries
     */
    List<PriceHistoryEntry> findAllByProductId(final Long productId);

    /**
     * Deletes all price history entries for a product.
     *
     * @param productId the product id
     */
    void deleteAllByProductId(final Long productId);
}

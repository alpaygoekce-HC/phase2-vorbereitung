package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * A repository for products.
 */
public interface ProductRepository extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    /**
     * Returns the stock of a product by id.
     *
     * @param id the id
     * @return an optional containing the stock, or {@code Optional.empty()} if the product does not exist
     */
    @Query("""
        select p.stock
        from Product p
        where p.id = :id
    """)
    Optional<Integer> findStockById(final Long id);

    /**
     * Decrements the stock of a product by the given quantity.
     *
     * @param id the id
     * @param quantity the quantity to decrement by
     * @return the number of affected rows
     */
    @Modifying
    @Query("""
        update Product p
        set p.stock = p.stock - :quantity
        where p.id = :id
          and p.stock >= :quantity
    """)
    int decrementStockById(final Long id, final Integer quantity);

    /**
     * Detaches the user of a product by user id.
     *
     * @param userId the user id
     */
    @Modifying
    @Query("""
        update Product p
        set p.user = null,
            p.visibility = ARCHIVED
        where p.user.id = :userId
    """)
    void detachUserAndArchiveByUserId(final Long userId);
}

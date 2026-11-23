package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * A repository for cart items.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * Returns whether a cart item with the given user and product id exists.
     *
     * @param userId the user id
     * @param productId the product id
     * @return {@code true} if such a cart item exists, {@code false}
     */
    boolean existsByUserIdAndProductId(final Long userId, final Long productId);

    /**
     * Returns all cart items by user id.
     *
     * @param userId the user id
     * @return a list of all cart items with the given user id
     */
    List<CartItem> findAllByUserId(final Long userId);

    /**
     * Deletes all cart items by user id.
     *
     * @param userId the user id
     */
    void deleteAllByUserId(final Long userId);

    /**
     * Deletes all cart items by product id.
     *
     * @param productId the product id
     */
    void deleteAllByProductId(final Long productId);
}

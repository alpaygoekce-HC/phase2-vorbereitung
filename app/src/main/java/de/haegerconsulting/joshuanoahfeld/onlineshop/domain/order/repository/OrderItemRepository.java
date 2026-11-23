package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * A repository for order items.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Returns all order items by order id.
     *
     * @param orderId the order id
     * @return a list of all order items with the given order id
     */
    List<OrderItem> findAllByOrderId(final Long orderId);

    /**
     * Detaches the product of an order item by product id.
     *
     * @param productId the product id
     */
    @Modifying
    @Query("""
        update OrderItem i
        set i.product = null
        where i.product.id = :productId
    """)
    void detachProductByProductId(final Long productId);
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * A repository for orders.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Returns a page of orders with the given user id.
     *
     * @param userId the user id
     * @param pageable the pagination parameters
     * @return a page of matching orders
     */
    Page<Order> findAllByUserId(final Long userId, final Pageable pageable);

    /**
     * Detaches the user of an order by user id.
     *
     * @param userId the user id
     */
    @Modifying
    @Query("""
        update Order o
        set o.user = null
        where o.user.id = :userId
    """)
    void detachUserByUserId(final Long userId);
}

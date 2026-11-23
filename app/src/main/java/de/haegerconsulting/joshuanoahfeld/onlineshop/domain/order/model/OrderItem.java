package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/**
 * An order item.
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public final class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    @Nullable
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    /**
     * Creates an instance of an {@code OrderItem} class.
     *
     * @param order the value for the {@code order} component
     * @param product the value for the {@code product} component
     * @param quantity the value for the {@code quantity} component
     */
    public OrderItem(final Order order, final Product product, final Integer quantity) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
    }
}

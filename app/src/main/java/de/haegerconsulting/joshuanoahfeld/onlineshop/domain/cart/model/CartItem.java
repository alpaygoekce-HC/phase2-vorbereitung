package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/**
 * A cart item.
 */
@Entity
@Table(
        name = "cart_items",
        uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "product_id" })
)
@Getter
@Setter
@NoArgsConstructor
public final class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    /**
     * Creates an instance of a {@code CartItem} class.
     *
     * @param user the value for the {@code user} component
     * @param product the value for the {@code product} component
     * @param quantity the value for the {@code quantity} component
     */
    public CartItem(final User user, final Product product, final Integer quantity) {
        this.user = user;
        this.product = product;
        this.quantity = quantity;
    }
}

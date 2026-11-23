package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * A product.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public final class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @Nullable
    private User user;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "original_price", nullable = false, updatable = false)
    private BigDecimal originalPrice;

    @Column(nullable = false)
    private Integer stock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibility visibility;

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("createdAt asc")
    private List<PriceHistoryEntry> priceHistory = new ArrayList<>();

    /**
     * Creates an instance of a {@code Product} class.
     *
     * @param user the value for the {@code user} component
     * @param name the value for the {@code name} component
     * @param category the value for the {@code category} component
     * @param price the value for the {@code price} component
     * @param stock the value for the {@code stock} component
     * @param visibility the value for the {@code visibility} component
     */
    public Product(
            @Nullable final User user,
            final String name,
            final Category category,
            final BigDecimal price,
            final Integer stock,
            final Visibility visibility
    ) {
        this.user = user;
        this.name = name;
        this.category = category;
        this.price = price;
        this.originalPrice = price;
        this.stock = stock;
        this.visibility = visibility;
    }
}

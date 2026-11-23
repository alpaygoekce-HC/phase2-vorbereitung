package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model;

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
import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A price history entry.
 */
@Entity
@Table(name = "price_history")
@Getter
@Setter
@NoArgsConstructor
public final class PriceHistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    @Nullable
    private Instant createdAt;

    /**
     * Creates an instance of a {@code PriceHistoryEntry} class.
     *
     * @param product the value for the {@code product} component
     * @param price the value for the {@code price} component
     */
    public PriceHistoryEntry(final Product product, final BigDecimal price) {
        this.product = product;
        this.price = price;
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * An order.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public final class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @Nullable
    private User user;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Creates an instance of an {@code Order} class.
     *
     * @param user the value for the {@code user} component
     */
    public Order(@Nullable final User user) {
        this.user = user;
    }
}

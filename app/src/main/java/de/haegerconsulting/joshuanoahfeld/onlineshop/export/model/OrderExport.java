package de.haegerconsulting.joshuanoahfeld.onlineshop.export.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * An order export.
 *
 * @param id the value for the {@code id} component
 * @param user the value for the {@code user} component
 * @param items the value for the {@code items} component
 */
public record OrderExport(Long id, User user, List<OrderItem> items) {

    /**
     * A user.
     *
     * @param id the value for the {@code id} component
     * @param firstName the value for the {@code firstName} component
     * @param lastName the value for the {@code lastName} component
     * @param dateOfBirth the value for the {@code dateOfBirth} component
     * @param gender the value for the {@code gender} component
     * @param country the value for the {@code country} component
     * @param job the value for the {@code job} component
     */
    public record User(
            Long id,
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            Gender gender,
            String country,
            String job
    ) { }

    /**
     * An order item.
     *
     * @param id the value for the {@code id} component
     * @param product the value for the {@code product} component
     * @param quantity the value for the {@code quantity} component
     */
    public record OrderItem(
            Long id,
            Product product,
            Integer quantity
    ) { }

    /**
     * A product.
     *
     * @param id the value for the {@code id} component
     * @param name the value for the {@code name} component
     * @param category the value for the {@code category} component
     * @param price the value for the {@code price} component
     */
    public record Product(Long id, String name, Category category, BigDecimal price) { }
}

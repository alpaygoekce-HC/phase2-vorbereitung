package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared;

/**
 * The visibility status.
 */
public enum Visibility {

    /**
     * Visible to all users.
     */
    VISIBLE,
    /**
     * Visible only to the owning user.
     */
    HIDDEN,
    /**
     * Not visible to any users.
     */
    ARCHIVED
}

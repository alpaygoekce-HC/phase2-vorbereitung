package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A result for getting an order.
 *
 * @param id the value for the {@code id} component
 * @param userId the value for the {@code userId} component
 * @param orderItemIds the value for the {@code orderItemIds} component
 */
public record OrderResult(Long id, @Nullable Long userId, List<Long> orderItemIds) { }

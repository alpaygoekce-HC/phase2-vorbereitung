package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;

/**
 * A command for getting all orders.
 *
 * @param userId the value for the {@code userId} component
 */
public record GetAllOrdersCommand(@Nullable @Min(1) Long userId, @NotNull Pageable pageable) { }

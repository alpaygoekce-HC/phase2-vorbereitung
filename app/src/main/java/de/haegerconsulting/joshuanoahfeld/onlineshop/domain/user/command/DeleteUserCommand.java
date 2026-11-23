package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for deleting a user.
 *
 * @param id the value for the {@code id} component
 */
public record DeleteUserCommand(@NotNull @Min(1) Long id) { }

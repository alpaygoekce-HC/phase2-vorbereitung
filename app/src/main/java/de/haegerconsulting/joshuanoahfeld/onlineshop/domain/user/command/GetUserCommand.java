package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A command for getting a user.
 *
 * @param id the value for the {@code id} component
 */
public record GetUserCommand(@NotNull @Min(1) Long id) { }

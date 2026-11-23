package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;

/**
 * A command for getting a paginated list of users.
 *
 * @param pageable the value for the {@code pageable} component
 */
public record GetAllUsersCommand(@NotNull Pageable pageable) { }

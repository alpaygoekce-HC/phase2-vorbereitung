package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/**
 * A response for getting a user.
 *
 * @param id the value for the {@code id} component
 * @param firstName the value for the {@code firstName} component
 * @param lastName the value for the {@code lastName} component
 * @param dateOfBirth the value for the {@code dateOfBirth} component
 * @param gender the value for the {@code gender} component
 * @param country the value for the {@code country} component
 * @param job the value for the {@code job} component
 */
public record UserResult(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        String country,
        @Nullable String job
) { }

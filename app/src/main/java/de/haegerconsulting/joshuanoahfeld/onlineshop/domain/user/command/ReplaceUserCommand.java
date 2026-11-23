package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/**
 * A command for updating a user.
 *
 * @param firstName the value for the {@code firstName} component
 * @param lastName the value for the {@code lastName} component
 * @param dateOfBirth the value for the {@code dateOfBirth} component
 * @param gender the value for the {@code gender} component
 * @param country the value for the {@code country} component
 * @param job the value for the {@code job} component
 */
public record ReplaceUserCommand(
        @NotNull @Min(1) Long id,
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotNull Gender gender,
        @NotBlank @Size(max = 100) String country,
        @Nullable @Size(min = 1, max = 100) String job
) { }

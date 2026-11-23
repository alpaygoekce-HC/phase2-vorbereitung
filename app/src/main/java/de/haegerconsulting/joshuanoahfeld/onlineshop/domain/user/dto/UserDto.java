package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/**
 * A data transfer object for a user.
 *
 * @param id the value for the {@code id} component
 * @param firstName the value for the {@code firstName} component
 * @param lastName the value for the {@code lastName} component
 * @param dateOfBirth the value for the {@code dateOfBirth} component
 * @param gender the value for the {@code gender} component
 * @param country the value for the {@code country} component
 * @param job the value for the {@code job} component
 */
@Schema(description = "A user")
public record UserDto(
        @Schema(description = "The unique identifier of the user", example = "1")
        Long id,
        @Schema(description = "The first name of the user", example = "Joshua")
        String firstName,
        @Schema(description = "The last name of the user", example = "Feld")
        String lastName,
        @Schema(description = "The date of birth of the user", example = "2001-11-20")
        LocalDate dateOfBirth,
        @Schema(description = "The gender of the user", example = "MAN")
        Gender gender,
        @Schema(description = "The country of the user", example = "DE")
        String country,
        @Schema(description = "The job of the user", example = "IT-Consultant")
        @Nullable String job
) { }

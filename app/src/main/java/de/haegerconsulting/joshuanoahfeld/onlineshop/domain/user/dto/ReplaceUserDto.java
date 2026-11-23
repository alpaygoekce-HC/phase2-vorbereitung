package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/**
 * A data transfer object for replacing a user.
 *
 * @param firstName the value for the {@code firstName} component
 * @param lastName the value for the {@code lastName} component
 * @param dateOfBirth the value for the {@code dateOfBirth} component
 * @param gender the value for the {@code gender} component
 * @param country the value for the {@code country} component
 * @param job the value for the {@code job} component
 */
@Schema(description = "Data to replace an existing user's mutable fields")
public record ReplaceUserDto(
        @Schema(description = "The new first name of the user", example = "Joshua")
        @NotBlank @Size(max = 50) String firstName,
        @Schema(description = "The new last name of the user", example = "Feld")
        @NotBlank @Size(max = 50) String lastName,
        @Schema(description = "The new date of birth of the user", example = "2001-11-20")
        @NotNull @Past LocalDate dateOfBirth,
        @Schema(description = "The new gender of the user", example = "MAN")
        @NotNull Gender gender,
        @Schema(description = "The new country of the user", example = "DE")
        @NotBlank @Size(max = 100) String country,
        @Schema(description = "The new job of the user", example = "IT-Consultant")
        @Nullable @Size(min = 1, max = 100) String job
) { }

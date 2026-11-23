package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/**
 * A user.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public final class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Nullable
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private String country;

    @Nullable
    private String job;

    /**
     * Creates an instance of a {@code User} class.
     *
     * @param firstName the value for the {@code firstName} component
     * @param lastName the value for the {@code lastName} component
     * @param dateOfBirth the value for the {@code dateOfBirth} component
     * @param gender the value for the {@code gender} component
     * @param country the value for the {@code country} component
     * @param job the value for the {@code job} component
     */
    public User(
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final Gender gender,
            final String country,
            @Nullable final String job
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.country = country;
        this.job = job;
    }
}

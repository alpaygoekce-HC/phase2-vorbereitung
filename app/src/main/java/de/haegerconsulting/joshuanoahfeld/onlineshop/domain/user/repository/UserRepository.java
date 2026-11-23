package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * A repository for users.
 */
public interface UserRepository extends JpaRepository<User, Long> {}

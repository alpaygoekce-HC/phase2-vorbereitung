package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.CreateUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.DeleteUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetAllUsersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.ReplaceUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.UserResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * A service for users.
 */
@Service
@Validated
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    private final CartItemRepository cartItemRepository;

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    /**
     * Creates a new user.
     *
     * @param command the create command
     * @return the id of the created user
     */
    @Transactional
    public Long create(@Valid final CreateUserCommand command) {
        return repository.save(new User(
                command.firstName(),
                command.lastName(),
                command.dateOfBirth(),
                command.gender(),
                command.country(),
                command.job()
        )).id();
    }

    /**
     * Returns all users.
     *
     * @return a list of all user results
     */
    @Transactional(readOnly = true)
    public Page<UserResult> getAll(@Valid final GetAllUsersCommand command) {
        return repository.findAll(command.pageable()).map(this::fromEntityToResult);
    }

    /**
     * Returns a user.
     *
     * @param command the get command
     * @return a user result
     */
    @Transactional(readOnly = true)
    public UserResult get(@Valid final GetUserCommand command) {
        final var id = command.id();
        return fromEntityToResult(repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id)));
    }

    /**
     * Replaces a user.
     *
     * @param command the replace command
     * @return the id of the replaced user
     */
    @Transactional
    public Long replace(@Valid final ReplaceUserCommand command) {
        final var id = command.id();
        final var user = repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        user.firstName(command.firstName());
        user.lastName(command.lastName());
        user.dateOfBirth(command.dateOfBirth());
        user.gender(command.gender());
        user.country(command.country());
        user.job(command.job());
        return id;
    }

    /**
     * Deletes a user.
     *
     * @param command the delete command
     */
    @Transactional
    public void delete(@Valid final DeleteUserCommand command) {
        final var id = command.id();
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        cartItemRepository.deleteAllByUserId(id);
        orderRepository.detachUserByUserId(id);
        productRepository.detachUserAndArchiveByUserId(id);
        repository.deleteById(id);
    }

    private UserResult fromEntityToResult(final User entity) {
        return new UserResult(
                entity.id(),
                entity.firstName(),
                entity.lastName(),
                entity.dateOfBirth(),
                entity.gender(),
                entity.country(),
                entity.job()
        );
    }
}

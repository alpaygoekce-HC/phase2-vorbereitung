package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CartItemResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.CreateCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.DeleteCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetAllCartItemsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.GetCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.command.ReplaceCartItemCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.CartItemAlreadyExistsException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.CartItemNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.InsufficientStockException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model.CartItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * A service for cart items.
 */
@Service
@Validated
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository repository;

    private final UserRepository userRepository;

    private final ProductRepository productRepository;

    /**
     * Creates a new cart item.
     *
     * @param command the create command
     * @return the id of the created cart item
     * @throws UserNotFoundException if the user does not exist
     * @throws ProductNotFoundException if the product does not exist
     * @throws CartItemAlreadyExistsException if the cart item already exists
     * @throws InsufficientStockException if the product stock is insufficient
     */
    @Transactional
    public Long create(@Valid final CreateCartItemCommand command) {
        final var userId = command.userId();
        final var productId = command.productId();
        final var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        final var product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        if (repository.existsByUserIdAndProductId(userId, productId)) {
            throw new CartItemAlreadyExistsException(userId, productId);
        }
        final var quantity = command.quantity();
        final var stock = product.stock();
        if (quantity > stock) {
            throw new InsufficientStockException(productId, quantity, stock);
        }
        return repository.save(new CartItem(user, product, quantity)).id();
    }

    /**
     * Returns all cart items.
     *
     * @param command the get-all command
     * @return a list of all cart item results
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional(readOnly = true)
    public List<CartItemResult> getAll(@Valid final GetAllCartItemsCommand command) {
        final var userId = command.userId();
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return repository.findAllByUserId(userId).stream()
                .map(this::fromEntityToResult).toList();
    }

    /**
     * Returns a cart item.
     *
     * @param command the get command
     * @return a cart item result
     * @throws CartItemNotFoundException if the cart item does not exist
     */
    @Transactional(readOnly = true)
    public CartItemResult get(@Valid final GetCartItemCommand command) {
        return fromEntityToResult(repository.findById(command.id())
                .orElseThrow(() -> new CartItemNotFoundException(command.id())));
    }

    /**
     * Replaces a cart item.
     *
     * @param command the replace command
     * @return the id of the replaced cart item
     * @throws CartItemNotFoundException if the cart item does not exist
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional
    public Long replace(@Valid final ReplaceCartItemCommand command) {
        final var id = command.id();
        final var cartItem = repository.findById(id)
                .orElseThrow(() -> new CartItemNotFoundException(id));
        final var productId = command.productId();
        final var product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        final var userId = cartItem.user().id();
        if (
                !productId.equals(cartItem.product().id())
                && repository.existsByUserIdAndProductId(userId, productId)
        ) {
            throw new CartItemAlreadyExistsException(userId, productId);
        }
        final var quantity = command.quantity();
        final var stock = product.stock();
        if (quantity > stock) {
            throw new InsufficientStockException(productId, quantity, stock);
        }
        cartItem.product(product);
        cartItem.quantity(command.quantity());
        return id;
    }

    /**
     * Deletes a cart item.
     *
     * @param command the delete command
     * @throws CartItemNotFoundException if the cart item does not exist
     */
    @Transactional
    public void delete(@Valid final DeleteCartItemCommand command) {
        final var id = command.id();
        if (!repository.existsById(id)) {
            throw new CartItemNotFoundException(id);
        }
        repository.deleteById(id);
    }

    /**
     * Deletes all cart items.
     *
     * @param command the delete-all command
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void deleteAll(@Valid final DeleteAllCartItemsCommand command) {
        final var userId = command.userId();
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        repository.deleteAllByUserId(userId);
    }

    private CartItemResult fromEntityToResult(final CartItem entity) {
        return new CartItemResult(
                entity.id(),
                entity.user().id(),
                entity.product().id(),
                entity.quantity()
        );
    }
}

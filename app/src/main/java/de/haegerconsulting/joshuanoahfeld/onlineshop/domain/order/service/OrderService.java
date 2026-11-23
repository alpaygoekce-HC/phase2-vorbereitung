package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.exception.InsufficientStockException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.CreateOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.DeleteOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetAllOrdersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.GetOrderCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.command.OrderResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.EmptyCartException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.exception.OrderNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * A service for orders.
 */
@Service
@Validated
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;

    private final OrderItemRepository orderItemRepository;

    private final UserRepository userRepository;

    private final CartItemRepository cartItemRepository;

    private final ProductRepository productRepository;

    /**
     * Creates a new order.
     *
     * @param command the create command
     * @return the id of the created order
     * @throws UserNotFoundException if the user does not exist
     * @throws EmptyCartException if the user's cart is empty
     * @throws ProductNotFoundException if a product in the cart does not exist
     * @throws InsufficientStockException if the product stock is insufficient
     */
    @Transactional
    public Long create(@Valid final CreateOrderCommand command) {
        final var userId = command.userId();
        final var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        final var cartItems = cartItemRepository.findAllByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new EmptyCartException(userId);
        }
        cartItems.forEach(cartItem -> {
            final var productId = cartItem.product().id();
            final var quantity = cartItem.quantity();
            final var affected = productRepository.decrementStockById(productId, quantity);
            if (affected == 0) {
                final var stock = productRepository.findStockById(productId)
                        .orElseThrow(() -> new ProductNotFoundException(productId));
                throw new InsufficientStockException(productId, quantity, stock);
            }
        });
        cartItemRepository.deleteAll(cartItems);

        final var order = repository.save(new Order(user));
        final var orderItems = cartItems.stream()
                .map(item -> new OrderItem(order, item.product(), item.quantity()))
                .toList();
        orderItemRepository.saveAll(orderItems);

        return order.id();
    }

    /**
     * Returns all orders.
     *
     * @param command the get-all command
     * @return a list of all order results
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional(readOnly = true)
    public Page<OrderResult> getAll(@Valid final GetAllOrdersCommand command) {
        final var userId = command.userId();
        final var pageable = command.pageable();

        if (userId == null) {
            return repository.findAll(pageable).map(this::fromEntityToResult);
        }
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return repository.findAllByUserId(userId, pageable).map(this::fromEntityToResult);
    }

    /**
     * Returns an order.
     *
     * @param command the get command
     * @return an order result
     * @throws OrderNotFoundException if the order does not exist
     */
    @Transactional(readOnly = true)
    public OrderResult get(@Valid final GetOrderCommand command) {
        final var id = command.id();
        return fromEntityToResult(repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id)));
    }

    /**
     * Deletes an order.
     *
     * @param command the delete command
     * @throws OrderNotFoundException if the order does not exist
     */
    @Transactional
    public void delete(@Valid final DeleteOrderCommand command) {
        final var id = command.id();
        if (!repository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private OrderResult fromEntityToResult(final Order entity) {
        final var user = entity.user();
        return new OrderResult(
                entity.id(),
                user == null ? null : user.id(),
                entity.items().stream().map(OrderItem::id).toList()
        );
    }
}

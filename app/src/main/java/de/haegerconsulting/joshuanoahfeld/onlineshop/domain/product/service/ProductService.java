package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.CreateProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.DeleteProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllProductsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ProductResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ReplaceProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.PriceHistoryRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductSpecifications.*;

/**
 * A service for products.
 */
@Service
@Validated
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    private final PriceHistoryRepository priceHistoryRepository;

    private final UserRepository userRepository;

    private final CartItemRepository cartItemRepository;

    private final OrderItemRepository orderItemRepository;

    /**
     * Creates a new product.
     *
     * @param command the create command
     * @return the id of the created product
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public Long create(@Valid final CreateProductCommand command) {
        final var userId = command.userId();
        final var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        final var product = repository.save(new Product(
                user,
                command.name(),
                command.category(),
                command.price(),
                command.stock(),
                command.visibility()
        ));
        priceHistoryRepository.save(new PriceHistoryEntry(product, command.price()));
        return product.id();
    }

    /**
     * Returns a paginated list of products.
     *
     * @return a page of product responses
     */
    @Transactional(readOnly = true)
    public Page<ProductResult> getAll(@Valid final GetAllProductsCommand command) {
        return repository.findAll(
                Specification
                        .where(hasUserId(command.userId()))
                        .and(hasCategory(command.category()))
                        .and(hasVisibility(command.visibility()))
                        .and(hasDiscount(command.discount())),
                command.pageable()
        ).map(this::fromEntityToResult);
    }

    /**
     * Returns a product.
     *
     * @param command the get command
     * @return a product result
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional(readOnly = true)
    public ProductResult get(@Valid final GetProductCommand command) {
        final var id = command.id();
        return fromEntityToResult(repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id)));
    }

    /**
     * Updates a product.
     *
     * @param command the update command
     * @return the id of the updated product
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional
    public Long replace(@Valid final ReplaceProductCommand command) {
        final var id = command.id();
        final var product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.name(command.name());
        product.category(command.category());
        if (!command.price().equals(product.price())) {
            priceHistoryRepository.save(new PriceHistoryEntry(product, command.price()));
        }
        product.price(command.price());
        product.stock(command.stock());
        product.visibility(command.visibility());
        return id;
    }

    /**
     * Deletes a product.
     *
     * @param command the delete command
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional
    public void delete(@Valid final DeleteProductCommand command) {
        final var id = command.id();
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        cartItemRepository.deleteAllByProductId(id);
        orderItemRepository.detachProductByProductId(id);
        priceHistoryRepository.deleteAllByProductId(id);
        repository.deleteById(id);
    }

    private ProductResult fromEntityToResult(final Product entity) {
        final var user = entity.user();
        return new ProductResult(
                entity.id(),
                user == null ? null : user.id(),
                entity.name(),
                entity.category(),
                entity.price(),
                entity.originalPrice(),
                entity.stock(),
                entity.visibility()
        );
    }
}

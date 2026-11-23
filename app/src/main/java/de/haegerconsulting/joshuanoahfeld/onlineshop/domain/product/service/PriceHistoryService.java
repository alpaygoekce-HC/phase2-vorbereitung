package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllPriceHistoryEntriesCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.PriceHistoryEntryResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.exception.ProductNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.PriceHistoryRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.PriceHistorySpecifications.*;

/**
 * A service for price history entries.
 */
@Service
@Validated
@RequiredArgsConstructor
public class PriceHistoryService {

    private final PriceHistoryRepository repository;
    private final ProductRepository productRepository;

    /**
     * Returns all price history entries for a product.
     *
     * @param command the get-all command
     * @return a list of price history entries
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional(readOnly = true)
    public List<PriceHistoryEntryResult> getAll(@Valid final GetAllPriceHistoryEntriesCommand command) {
        if (!productRepository.existsById(command.productId())) {
            throw new ProductNotFoundException(command.productId());
        }
        return repository.findAll(Specification
                .where(hasProductId(command.productId()))
                .and(wasCreatedWithinDays(command.days()))
        ).stream().map(model -> new PriceHistoryEntryResult(
                model.id(), model.product().id(), model.price(), model.createdAt()
        )).toList();
    }
}

package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllPriceHistoryEntriesCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.PriceHistoryEntryDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service.PriceHistoryService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A controller for price history entries.
 */
@RestController
@RequestMapping("/products/{productId}/price-history")
@RequiredArgsConstructor
public final class PriceHistoryController implements PriceHistoryApi {

    private final PriceHistoryService service;

    /**
     * Returns all price history entries for a product.
     *
     * @param productId the product id
     * @param days an optional filter for the number of days to look back
     * @return an ok response with a list of price history entries body
     */
    @GetMapping
    @Override
    public ResponseEntity<List<PriceHistoryEntryDto>> getAll(
            @PathVariable @Min(1) final Long productId,
            @Nullable @RequestParam(required = false) @Min(1) final Integer days
    ) {
        return ResponseEntity.ok(service.getAll(new GetAllPriceHistoryEntriesCommand(
                productId, days
        )).stream().map(result -> new PriceHistoryEntryDto(
                result.id(), result.productId(), result.price(), result.createdAt()
        )).toList());
    }
}

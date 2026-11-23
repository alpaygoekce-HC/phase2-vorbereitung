package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.CreateProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.DeleteProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetAllProductsCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.GetProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ProductResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.command.ReplaceProductCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.CreateProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.ProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.ReplaceProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.service.ProductService;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.Range;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * A controller for products.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public final class ProductController implements ProductApi {

    private final ProductService service;

    /**
     * Creates a new product.
     *
     * @param dto the product data
     * @return a created response with a location header
     */
    @PostMapping
    @Override
    public ResponseEntity<Void> create(@Valid @RequestBody final CreateProductDto dto) {
        final var id = service.create(new CreateProductCommand(
                dto.userId(), dto.name(), dto.category(), dto.price(), dto.stock(), dto.visibility()
        ));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(id).toUri()).build();
    }

    /**
     * Returns a paginated list of products.
     *
     * @param userId an optional user id filter
     * @param category an optional category filter
     * @param visibility an optional visibility filter
     * @param discount an optional discount filter
     * @param pageable the pagination parameters
     * @return an ok response with a page of products body
     */
    @GetMapping
    @Override
    public ResponseEntity<Page<ProductDto>> getAll(
            @Nullable @RequestParam(required = false) @Min(value = 1)
            final Long userId,
            @Nullable @RequestParam(required = false)
            final Category category,
            @Nullable @RequestParam(required = false)
            final Visibility visibility,
            @Nullable @RequestParam(required = false) @Range(min = 0, max = 100)
            final Integer discount,
            final Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(new GetAllProductsCommand(
                userId, category, visibility, discount, pageable
        )).map(this::fromResultToDto));
    }

    /**
     * Returns a product.
     *
     * @param id the id
     * @return an ok response with the product body
     */
    @GetMapping("/{id}")
    @Override
    public ResponseEntity<ProductDto> get(@PathVariable @Min(1) final Long id) {
        return ResponseEntity.ok(fromResultToDto(service.get(new GetProductCommand(id))));
    }

    /**
     * Replaces a product.
     *
     * @param id the id
     * @param dto the product data
     * @return a no-content response with a location header
     */
    @PutMapping("/{id}")
    @Override
    public ResponseEntity<Void> replace(
            @PathVariable @Min(1) final Long id,
            @Valid @RequestBody final ReplaceProductDto dto
    ) {
        service.replace(new ReplaceProductCommand(
                id, dto.name(), dto.category(), dto.price(), dto.stock(), dto.visibility()
        ));
        return ResponseEntity.noContent()
                .location(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).build();
    }

    /**
     * Deletes a product.
     *
     * @param id the id
     * @return a no-content response
     */
    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable @Min(1) final Long id) {
        service.delete(new DeleteProductCommand(id));
        return ResponseEntity.noContent().build();
    }

    private ProductDto fromResultToDto(final ProductResult result) {
        return new ProductDto(
                result.id(),
                result.userId(),
                result.name(),
                result.category(),
                result.price(),
                result.originalPrice(),
                result.stock(),
                result.visibility()
        );
    }
}

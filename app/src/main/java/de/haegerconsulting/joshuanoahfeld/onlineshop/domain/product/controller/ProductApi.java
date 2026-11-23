package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.CreateProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.PageProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.ProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.ReplaceProductDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.hibernate.validator.constraints.Range;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(
        name = "Products",
        description = "Operations for creating, retrieving, updating, and deleting products"
)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface ProductApi {

    @Operation(
            summary = "Create a product",
            description = "Creates a new product for the given user and records its initial price "
                    + "as the first entry in its price history."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Product created",
            headers = @Header(
                    name = "Location",
                    description = "URI of the newly created product",
                    schema = @Schema(type = "string", format = "uri")
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Validation failed for the request body",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "The referenced user does not exist",
            content = @Content
    )
    ResponseEntity<Void> create(
            @Parameter(
                    description = "Data for the product to create",
                    content = @Content(schema = @Schema(implementation = CreateProductDto.class))
            )
            @Valid @RequestBody final CreateProductDto dto
    );

    @Operation(
            summary = "List products",
            description = "Returns a paginated list of products, optionally filtered by owner, "
                    + "category, visibility, and discount percentage."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Paginated list of products",
            content = @Content(schema = @Schema(implementation = PageProductDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "One or more filter or pagination parameters are invalid",
            content = @Content
    )
    ResponseEntity<Page<ProductDto>> getAll(
            @Parameter(description = "Only return products owned by this user", example = "1")
            @RequestParam(required = false) @Min(1) final Long userId,
            @Parameter(description = "Only return products in this category", example = "BOOKS")
            @RequestParam(required = false) final Category category,
            @Parameter(
                    description = "Only return products with this visibility",
                    example = "VISIBLE"
            )
            @RequestParam(required = false) final Visibility visibility,
            @Parameter(
                    description = "Only return products discounted by at least this percentage "
                            + "relative to their original price",
                    example = "5"
            )
            @RequestParam(required = false) @Range(min = 0, max = 100) final Integer discount,
            @ParameterObject
            @PageableDefault(sort = "id") final Pageable pageable
    );

    @Operation(summary = "Get a product", description = "Returns a single product by its id.")
    @ApiResponse(
            responseCode = "200",
            description = "The product",
            content = @Content(schema = @Schema(implementation = ProductDto.class))
    )
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No product exists with the given id",
            content = @Content
    )
    ResponseEntity<ProductDto> get(
            @Parameter(description = "The unique identifier of the product", example = "1")
            @PathVariable @Min(1) final Long id
    );

    @Operation(
            summary = "Replace a product",
            description = "Replaces all mutable fields of an existing product. If the price differs "
                    + "from the current price, a new entry is appended to the product's price "
                    + "history."
    )
    @ApiResponse(
            responseCode = "204",
            description = "Product replaced",
            headers = @Header(
                    name = "Location",
                    description = "URI of the replaced product",
                    schema = @Schema(type = "string", format = "uri")
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Validation failed for the id or request body",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "No product exists with the given id",
            content = @Content
    )
    ResponseEntity<Void> replace(
            @Parameter(description = "The unique identifier of the product", example = "1")
            @PathVariable @Min(1) final Long id,
            @Parameter(
                    description = "New data for the product",
                    content = @Content(schema = @Schema(implementation = ReplaceProductDto.class))
            )
            @Valid @RequestBody final ReplaceProductDto dto
    );

    @Operation(
            summary = "Delete a product",
            description = "Deletes a product and its price history. Any cart items referencing the "
                    + "product are removed, and any order items referencing it are detached but "
                    + "retained."
    )
    @ApiResponse(responseCode = "204", description = "Product deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No product exists with the given id",
            content = @Content
    )
    ResponseEntity<Void> delete(
            @Parameter(description = "The unique identifier of the product", example = "1")
            @PathVariable @Min(1) final Long id
    );
}

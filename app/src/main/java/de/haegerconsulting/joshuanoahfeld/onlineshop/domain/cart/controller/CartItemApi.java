package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.CartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.CreateCartItemDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.dto.ReplaceCartItemDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Tag(
        name = "Cart Items",
        description = "Operations for creating, retrieving, updating, and deleting cart items"
)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface CartItemApi {

    @Operation(
            summary = "Create a cart item",
            description = "Adds a product to a user's cart with the given quantity. A user can "
                    + "have at most one cart item per product; creating a second item for the "
                    + "same product fails. The requested quantity must not exceed the product's "
                    + "available stock."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Cart item created",
            headers = @Header(
                    name = "Location",
                    description = "URI of the newly created cart item",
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
            description = "No user exists with the given userId, or no product exists with the "
                    + "given productId",
            content = @Content
    )
    ResponseEntity<Void> create(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId,
            @Parameter(
                    description = "Data for the cart item to create",
                    content = @Content(schema = @Schema(implementation = CreateCartItemDto.class))
            )
            @Valid @RequestBody final CreateCartItemDto dto
    );

    @Operation(
            summary = "List cart items",
            description = "Returns all cart items belonging to the given user."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of cart items",
            content = @Content(array = @ArraySchema(schema = @Schema(
                    implementation = CartItemDto.class
            )))
    )
    @ApiResponse(
            responseCode = "404",
            description = "No user exists with the given userId",
            content = @Content
    )
    ResponseEntity<List<CartItemDto>> getAll(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId
    );

    @Operation(summary = "Get a cart item", description = "Returns a single cart item by its id.")
    @ApiResponse(
            responseCode = "200",
            description = "The cart item",
            content = @Content(schema = @Schema(implementation = CartItemDto.class))
    )
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No cart item exists with the given id",
            content = @Content
    )
    ResponseEntity<CartItemDto> get(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId,
            @Parameter(description = "The unique identifier of the cart item", example = "1")
            @PathVariable @Min(1) final Long id
    );

    @Operation(
            summary = "Replace a cart item",
            description = "Replaces all mutable fields of an existing cart item. A user can have "
                    + "at most one cart item per product; creating a second item for the same "
                    + "product fails. The requested quantity must not exceed the product's "
                    + "available stock."
    )
    @ApiResponse(
            responseCode = "204",
            description = "Cart item replaced",
            headers = @Header(
                    name = "Location",
                    description = "URI of the replaced cart item",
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
            description = "No cart item exists with the given id, or no product exists with the "
                    + "given productId",
            content = @Content
    )
    ResponseEntity<Void> replace(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId,
            @Parameter(description = "The unique identifier of the cart item", example = "1")
            @PathVariable @Min(1) final Long id,
            @Parameter(
                    description = "New data for the cart item",
                    content = @Content(schema = @Schema(implementation = CartItemDto.class))
            )
            @Valid @RequestBody final ReplaceCartItemDto dto
    );

    @Operation(summary = "Delete a cart item", description = "Deletes a single cart item by its "
            + "id.")
    @ApiResponse(responseCode = "204", description = "Cart item deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No cart item exists with the given id",
            content = @Content
    )
    ResponseEntity<Void> delete(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId,
            @Parameter(description = "The unique identifier of the cart item", example = "1")
            @PathVariable @Min(1) final Long id
    );

    @Operation(
            summary = "Delete all cart items",
            description = "Deletes all cart items belonging to the given user."
    )
    @ApiResponse(responseCode = "204", description = "All cart items deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "The userId is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No user exists with the given userId",
            content = @Content
    )
    ResponseEntity<Void> deleteAll(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long userId
    );
}

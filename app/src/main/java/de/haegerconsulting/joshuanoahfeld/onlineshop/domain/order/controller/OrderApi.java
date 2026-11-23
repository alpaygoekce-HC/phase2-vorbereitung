package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.CreateOrderDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.OrderDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.PageOrderDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Orders", description = "Operations for creating, retrieving, and deleting orders")
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface OrderApi {

    @Operation(
            summary = "Create an order",
            description = "Creates a new order from the contents of the given user's cart. The "
                    + "user's cart must not be empty. On success, each ordered product's stock is "
                    + "decremented by the ordered quantity, and the user's cart is emptied."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Order created",
            headers = @Header(
                    name = "Location",
                    description = "URI of the newly created order",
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
            description = "No user exists with the given userId",
            content = @Content
    )
    ResponseEntity<Void> create(
            @Parameter(
                    description = "Data for the order to create",
                    content = @Content(schema = @Schema(implementation = CreateOrderDto.class))
            )
            @Valid @RequestBody final CreateOrderDto dto
    );

    @Operation(
            summary = "List orders",
            description = "Returns a paginated list of orders, optionally filtered by user."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Paginated list of orders",
            content = @Content(schema = @Schema(implementation = PageOrderDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "One or more filter or pagination parameters are invalid",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "No user exists with the given userId",
            content = @Content
    )
    ResponseEntity<Page<OrderDto>> getAll(
            @Parameter(description = "Only return orders placed by this user", example = "1")
            @RequestParam(required = false) @Min(1) final Long userId,
            @ParameterObject
            @PageableDefault(sort = "id") final Pageable pageable
    );

    @Operation(summary = "Get an order", description = "Returns a single order by its id.")
    @ApiResponse(
            responseCode = "200",
            description = "The order",
            content = @Content(schema = @Schema(implementation = OrderDto.class))
    )
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No order exists with the given id",
            content = @Content
    )
    ResponseEntity<OrderDto> get(
            @Parameter(description = "The unique identifier of the order", example = "1")
            @PathVariable @Min(1) final Long id
    );

    @Operation(summary = "Delete an order", description = "Deletes an order by its id.")
    @ApiResponse(responseCode = "204", description = "Order deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No order exists with the given id",
            content = @Content
    )
    ResponseEntity<Void> delete(
            @Parameter(description = "The unique identifier of the order", example = "1")
            @PathVariable @Min(1) final Long id
    );
}

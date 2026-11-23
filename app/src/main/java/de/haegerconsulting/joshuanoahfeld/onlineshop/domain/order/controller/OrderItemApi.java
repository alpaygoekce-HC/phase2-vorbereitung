package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto.OrderItemDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Tag(
        name = "Order Items",
        description = "Operations for retrieving an order's items"
)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface OrderItemApi {

    @Operation(
            summary = "List order items",
            description = "Returns all order items belonging to the given order."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of order items",
            content = @Content(array = @ArraySchema(schema = @Schema(
                    implementation = OrderItemDto.class
            )))
    )
    @ApiResponse(responseCode = "400", description = "The orderId is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No order exists with the given orderId",
            content = @Content
    )
    ResponseEntity<List<OrderItemDto>> getAll(
            @Parameter(description = "The unique identifier of the order", example = "1")
            @PathVariable @Min(1) final Long orderId
    );

    @Operation(
            summary = "Get an order item",
            description = "Returns a single order item by its id."
    )
    @ApiResponse(
            responseCode = "200",
            description = "The order item",
            content = @Content(schema = @Schema(implementation = OrderItemDto.class))
    )
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No order item exists with the given id",
            content = @Content
    )
    ResponseEntity<OrderItemDto> get(
            @Parameter(description = "The unique identifier of the order", example = "1")
            @PathVariable @Min(1) final Long orderId,
            @Parameter(description = "The unique identifier of the order item", example = "1")
            @PathVariable @Min(1) final Long id
    );
}

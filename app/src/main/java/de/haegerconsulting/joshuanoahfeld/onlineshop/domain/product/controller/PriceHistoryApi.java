package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto.PriceHistoryEntryDto;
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
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Tag(
        name = "Price History",
        description = "Operations for retrieving a product's price history"
)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface PriceHistoryApi {

    @Operation(
            summary = "List price history entries",
            description = "Returns all price history entries for the given product, in the order "
                    + "they were recorded. A new entry is recorded whenever the product is created "
                    + "or its price is replaced with a different value."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of price history entries",
            content = @Content(array = @ArraySchema(schema = @Schema(
                    implementation = PriceHistoryEntryDto.class
            )))
    )
    @ApiResponse(responseCode = "400", description = "The productId is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No product exists with the given productId",
            content = @Content
    )
    ResponseEntity<List<PriceHistoryEntryDto>> getAll(
            @Parameter(description = "The unique identifier of the product", example = "1")
            @PathVariable @Min(1) final Long productId,
            @Parameter(description = "Only return entries from the last N days", example = "365")
            @RequestParam(required = false) @Min(1) final Integer days
    );
}

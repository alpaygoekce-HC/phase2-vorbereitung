package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.CreateUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.PageUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.ReplaceUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.UserDto;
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
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(
        name = "Users",
        description = "Operations for creating, retrieving, updating, and deleting users"
)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public interface UserApi {

    @Operation(summary = "Create a user", description = "Creates a new user.")
    @ApiResponse(
            responseCode = "201",
            description = "User created",
            headers = @Header(
                    name = "Location",
                    description = "URI of the newly created user",
                    schema = @Schema(type = "string", format = "uri")
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Validation failed for the request body",
            content = @Content
    )
    ResponseEntity<Void> create(
            @Parameter(
                    description = "Data for the user to create",
                    content = @Content(schema = @Schema(implementation = CreateUserDto.class))
            )
            @Valid @RequestBody final CreateUserDto dto
    );

    @Operation(summary = "List users", description = "Returns a paginated list of all users.")
    @ApiResponse(
            responseCode = "200",
            description = "Paginated list of users",
            content = @Content(schema = @Schema(implementation = PageUserDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "One or more pagination parameters are invalid",
            content = @Content
    )
    ResponseEntity<Page<UserDto>> getAll(
            @ParameterObject
            @PageableDefault(sort = "id") final Pageable pageable
    );

    @Operation(summary = "Get a user", description = "Returns a single user by its id.")
    @ApiResponse(
            responseCode = "200",
            description = "The user",
            content = @Content(schema = @Schema(implementation = UserDto.class))
    )
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No user exists with the given id",
            content = @Content
    )
    ResponseEntity<UserDto> get(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long id
    );

    @Operation(
            summary = "Replace a user",
            description = "Replaces all mutable fields of an existing user."
    )
    @ApiResponse(
            responseCode = "204",
            description = "User replaced",
            headers = @Header(
                    name = "Location",
                    description = "URI of the replaced user",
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
            description = "No user exists with the given id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    ResponseEntity<Void> replace(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long id,
            @Parameter(
                    description = "New data for the user",
                    content = @Content(schema = @Schema(implementation = ReplaceUserDto.class))
            )
            @Valid @RequestBody final ReplaceUserDto dto
    );

    @Operation(
            summary = "Delete a user",
            description = "Deletes a user. Cart items belonging to the user are removed, orders "
                    + "placed by the user are detached but retained, and products owned by the "
                    + "user are detached and archived."
    )
    @ApiResponse(responseCode = "204", description = "User deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "The id is invalid", content = @Content)
    @ApiResponse(
            responseCode = "404",
            description = "No user exists with the given id",
            content = @Content
    )
    ResponseEntity<Void> delete(
            @Parameter(description = "The unique identifier of the user", example = "1")
            @PathVariable @Min(1) final Long id
    );
}

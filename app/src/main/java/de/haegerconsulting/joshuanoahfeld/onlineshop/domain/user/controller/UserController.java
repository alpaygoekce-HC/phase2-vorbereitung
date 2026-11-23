package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.CreateUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.DeleteUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetAllUsersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.ReplaceUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.UserResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.CreateUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.ReplaceUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.UserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * A controller for users.
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public final class UserController implements UserApi {

    private final UserService service;

    /**
     * Creates a new user.
     *
     * @param dto the user data
     * @return a created response with a location header
     */
    @PostMapping
    @Override
    public ResponseEntity<Void> create(@Valid @RequestBody final CreateUserDto dto) {
        final var id = service.create(new CreateUserCommand(
                dto.firstName(),
                dto.lastName(),
                dto.dateOfBirth(),
                dto.gender(),
                dto.country(),
                dto.job()
        ));
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}").buildAndExpand(id).toUri()
        ).build();
    }

    /**
     * Returns all users.
     *
     * @param pageable the pagination parameters
     * @return an ok response with a page of users
     */
    @GetMapping
    @Override
    public ResponseEntity<Page<UserDto>> getAll(final Pageable pageable) {
        return ResponseEntity.ok(service.getAll(new GetAllUsersCommand(pageable))
                .map(this::fromResultToDto));
    }

    /**
     * Returns a user.
     *
     * @param id the id
     * @return an ok response with the user
     */
    @GetMapping("/{id}")
    @Override
    public ResponseEntity<UserDto> get(@PathVariable @Min(1) final Long id) {
        return ResponseEntity.ok(fromResultToDto(service.get(new GetUserCommand(id))));
    }

    /**
     * Replaces a user.
     *
     * @param id the id
     * @param dto the user data
     * @return a no-content response with a location header
     */
    @PutMapping("/{id}")
    @Override
    public ResponseEntity<Void> replace(
            @PathVariable @Min(1) final Long id,
            @Valid @RequestBody final ReplaceUserDto dto
    ) {
        service.replace(new ReplaceUserCommand(
                id,
                dto.firstName(),
                dto.lastName(),
                dto.dateOfBirth(),
                dto.gender(),
                dto.country(),
                dto.job()
        ));
        return ResponseEntity.noContent()
                .location(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).build();
    }

    /**
     * Deletes a user.
     *
     * @param id the id
     * @return a no-content response
     */
    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable @Min(1) final Long id) {
        service.delete(new DeleteUserCommand(id));
        return ResponseEntity.noContent().build();
    }

    private UserDto fromResultToDto(final UserResult result) {
        return new UserDto(
                result.id(),
                result.firstName(),
                result.lastName(),
                result.dateOfBirth(),
                result.gender(),
                result.country(),
                result.job()
        );
    }
}

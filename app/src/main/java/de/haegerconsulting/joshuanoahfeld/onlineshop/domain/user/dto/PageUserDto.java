package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

/**
 * A data transfer object for a page of users.
 */
@Schema(description = "A page of users")
public interface PageUserDto extends Page<UserDto> { }

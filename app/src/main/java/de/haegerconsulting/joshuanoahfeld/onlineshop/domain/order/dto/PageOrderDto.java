package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

/**
 * A data transfer object for a page of orders.
 */
@Schema(description = "A page of orders")
public interface PageOrderDto extends Page<OrderDto> { }

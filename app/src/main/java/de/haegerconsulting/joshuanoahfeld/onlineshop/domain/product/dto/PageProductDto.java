package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

/**
 * A data transfer object for a page of products.
 */
@Schema(description = "A page of products")
public interface PageProductDto extends Page<ProductDto> { }

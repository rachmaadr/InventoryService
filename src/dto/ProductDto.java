package dto;

import java.math.BigDecimal;

/**
 * !Product DTO (request-level). Price is in smallest unit (IDR, whole rupiah).
 */
public record ProductDto(String name, BigDecimal price) {
}
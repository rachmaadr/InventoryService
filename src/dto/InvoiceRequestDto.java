package dto;

import java.util.List;

/**
 * Invoice request: list of cart items, optional discount code and percent (full
 * integer, e.g. 10 for 10%).
 */
public record InvoiceRequestDto(List<CartItemDto> items, String discountCode, Integer discountPercent) {
}
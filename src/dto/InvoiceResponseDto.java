package dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * note:
 * !Invoice response contains numeric totals and formatted Strings for UI
 */
public record InvoiceResponseDto(
    List<CartItemDto> items,
    BigDecimal subtotal,
    BigDecimal discountAmount,
    BigDecimal tax,
    BigDecimal serviceFee,
    BigDecimal total,
    String formattedSubtotal,
    String formattedDiscount,
    String formattedTax,
    String formattedServiceFee,
    String formattedTotal,
    String discountCode) {
}

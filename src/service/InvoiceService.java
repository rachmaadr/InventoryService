package service;

import dto.CartItemDto;
import dto.InvoiceRequestDto;
import dto.InvoiceResponseDto;

import java.math.BigDecimal;
import java.util.List;
import java.math.RoundingMode;

/**
 * !NOTE:
 * *InvoiceService is a code section for calculating the invoice total using BigDecimal. some of these code are used to calculated:
 * ?Tax (VAT) = Still waiting for information from finance department
 * *Service Fee = 1000 IDR
 * *Discount percentage applied to the subtotal (if available)
 */
public class InvoiceService {
  private static final BigDecimal PPN = new BigDecimal("0.11");
  private static final BigDecimal SERVICE_FEE = new BigDecimal("1000");

  private final MoneyFormatter formatter;

  public InvoiceService(MoneyFormatter formatter) {
    this.formatter = formatter;
  }

  public InvoiceResponseDto calculate(InvoiceRequestDto req) {
    List<CartItemDto> items = req.items();

    BigDecimal subtotal = items.stream()
        .map(CartItemDto::subtotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    BigDecimal discountAmount = BigDecimal.ZERO;
    if (req.discountCode() != null && req.discountPercent() != null) {
      discountAmount = subtotal
          .multiply(BigDecimal.valueOf(req.discountPercent()))
          .divide(BigDecimal.valueOf(100));
    }

    BigDecimal afterDiscount = subtotal.subtract(discountAmount);
    BigDecimal tax = afterDiscount.multiply(PPN).setScale(0, RoundingMode.HALF_UP);
    BigDecimal total = afterDiscount.add(tax).add(SERVICE_FEE);

    // *Build response with formatted strings for client UI
    return new InvoiceResponseDto(
        items,
        subtotal,
        discountAmount,
        tax,
        SERVICE_FEE,
        total,
        formatter.idCurrencyNoFraction(subtotal),
        discountAmount.compareTo(BigDecimal.ZERO) > 0 ? "-" + formatter.idCurrencyNoFraction(discountAmount)
            : formatter.idCurrencyNoFraction(BigDecimal.ZERO),
        formatter.idCurrencyNoFraction(tax),
        formatter.idCurrencyNoFraction(SERVICE_FEE),
        formatter.idCurrencyNoFraction(total),
        req.discountCode());
  }
}

package dto;
import java.math.BigDecimal;
/**
 * !cart item DTO. quantity is integer. subTotal() to computes price * quantity
 */
public record CartItemDto(ProductDto product, int quantity) {
  public BigDecimal subtotal(){
    return product.price().multiply(BigDecimal.valueOf(quantity));
  }
}

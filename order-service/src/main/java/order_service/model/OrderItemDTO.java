package order_service.model;

import lombok.Getter;
import lombok.Setter;
import order_service.entities.OrderItem;

import java.math.BigDecimal;

@Setter
@Getter
public class OrderItemDTO {
    private Long productId;
    private BigDecimal price;
    private Integer quantity;

    public OrderItemDTO(Long productId, BigDecimal price, Integer quantity) {
        this.productId = productId;
        this.price = price;
        this.quantity = quantity;
    }

    public static OrderItemDTO fromEntity (OrderItem orderItem) {
        return new OrderItemDTO(
                orderItem.getProductId(),
                orderItem.getPrice(),
                orderItem.getQuantity()
        );
    }
}

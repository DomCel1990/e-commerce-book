package order_service.model;

import lombok.Getter;
import lombok.Setter;
import order_service.entities.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class OrderDTO {

    private Long userId;
    private String status;
    private BigDecimal totalPrice;
    private LocalDateTime localDateTime;
    private List<OrderItemDTO> items;

    public OrderDTO(Long userId, String status, BigDecimal totalPrice, LocalDateTime localDateTime, List<OrderItemDTO> items) {
        this.userId = userId;
        this.status = status;
        this.totalPrice = totalPrice;
        this.localDateTime = localDateTime;
        this.items = items;
    }

    public static OrderDTO fromEntity (Order order) {
        return new OrderDTO(
                order.getUserId(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getOrderDate(),
                order.getItems().stream().map(orderItem -> OrderItemDTO.fromEntity(orderItem)).toList()
        );
    }
}

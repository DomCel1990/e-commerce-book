package order_service.model;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreatedEvent {

    private Long orderId;
    private List<StockReductionDTO> items;

}

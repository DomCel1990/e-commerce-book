package order_service.model;

import lombok.Data;

@Data
public class StockResponseEvent {

    private Long orderId;

    private String status;

    private String reason;

}

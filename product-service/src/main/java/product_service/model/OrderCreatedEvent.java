package product_service.model;

import java.util.List;

public record OrderCreatedEvent(Long orderId, List<StockReductionDTO> items) {
}

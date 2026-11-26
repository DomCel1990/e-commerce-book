package order_service.model;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDTO {
    private Long userId;
    private List<StockReductionDTO> stockReductionDTOS;
}

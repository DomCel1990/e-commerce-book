package order_service.services;

import order_service.entities.Order;
import order_service.model.StockResponseEvent;
import order_service.repositories.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockResponseConsumer {

    private final OrderRepository orderRepository;

    public StockResponseConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(topics = "stock-responses", groupId = "order-service-group")
    @Transactional
    public void consumerStockResponse (StockResponseEvent event) {

        Order order = orderRepository
                .findById(event.getOrderId())
                .orElseThrow(() -> new IllegalStateException("Ordine non trovato: " + event.getOrderId()));

        if ("RESERVED".equals(event.getStatus()))
            order.setStatus("RESERVED");
        else
            order.setStatus("REJECTED");

        orderRepository.save(order);

    }
}

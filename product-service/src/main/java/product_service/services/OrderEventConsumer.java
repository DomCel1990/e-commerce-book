package product_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import product_service.model.OrderCreatedEvent;
import product_service.model.StockResponseEvent;

@Service
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ProductService productService;
    private final KafkaTemplate<String, StockResponseEvent> kafkaTemplate;

    public OrderEventConsumer(ProductService productService, KafkaTemplate<String, StockResponseEvent> kafkaTemplate) {
        this.productService = productService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "order-events",
            groupId = "product-service-group",
            properties = "spring.json.value.default.type=product_service.model.OrderCreatedEvent"
    )
    public void consumerOrderCreate(OrderCreatedEvent orderCreatedEvent) {
        log.info("Ricevuto OrderCreatedEvent per orderId={} con {} articoli",
                orderCreatedEvent.orderId(),
                orderCreatedEvent.items() != null ? orderCreatedEvent.items().size() : 0);

        StockResponseEvent responseEvent = new StockResponseEvent();
        responseEvent.setOrderId(orderCreatedEvent.orderId());

        log.info("Stock riservato con successo per items={}", orderCreatedEvent.items());
        try {
            productService.setStock(orderCreatedEvent.items());
            responseEvent.setStatus("RESERVED");
            log.info("Stock riservato con successo per orderId={}", orderCreatedEvent.orderId());
        } catch (Exception e) {
            responseEvent.setStatus("REJECTED");
            responseEvent.setReason(e.getMessage());
            log.error("Errore durante l'aggiornamento dello stock per orderId={}: {}",
                    orderCreatedEvent.orderId(), e.getMessage(), e);
        }

        String key = String.valueOf(responseEvent.getOrderId());
        kafkaTemplate.send("stock-responses", key, responseEvent)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Inviato StockResponseEvent [status={}] su topic 'stock-responses' per orderId={}",
                                responseEvent.getStatus(), key);
                    } else {
                        log.error("Errore nell'invio di StockResponseEvent su Kafka per orderId={}", key, ex);
                    }
                });
    }
}
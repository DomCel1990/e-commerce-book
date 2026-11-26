package product_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import product_service.entities.Product;
import product_service.model.ProductEnrichedEvent;
import product_service.repositories.ProductRepository;

@Service
public class AiEventConsumer {

    private static final Logger logg = LoggerFactory.getLogger(AiEventConsumer.class);

    private final ProductRepository productRepository;

    public AiEventConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    @KafkaListener(
            topics = "product-enriched",
            groupId = "product-service-group",
            properties = "spring.json.value.default.type=product_service.model.ProductEnrichedEvent"
    )
    public void consumerProductDescription (ProductEnrichedEvent productEnrichedEvent) {

        logg.info("Ricevuto evento AI per prodotto id={}", productEnrichedEvent.id());

        productRepository.findById(productEnrichedEvent.id()).ifPresentOrElse(
                product -> product.setDescription(productEnrichedEvent.description()),
                () -> logg.warn("Prodotto id={} non trovato, aggiornamento ignorato", productEnrichedEvent.id())
        );
    }
}

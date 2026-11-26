package product_service.services;

import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import product_service.client.AiServiceClient;
import product_service.entities.Product;
import product_service.model.ProductCreatedEvent;
import product_service.model.ProductDTO;
import product_service.model.StockReductionDTO;
import product_service.repositories.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate;
    private final AiServiceClient aiServiceClient;

    public ProductService(ProductRepository productRepository, KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate, AiServiceClient aiServiceClient) {
        this.productRepository = productRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.aiServiceClient = aiServiceClient;
    }

    public ProductDTO createProduct (ProductDTO productRequest) {
        Product product = ProductDTO.dtoToEntity(productRequest);

        Product productdb = productRepository.save(product);

        kafkaTemplate.send("product-created", String.valueOf(productdb.getId()), ProductCreatedEvent.fromEntity(productdb));

        return ProductDTO.fromEntity(productdb);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProduct () {
        return productRepository
                .findAll()
                .stream()
                .map(product -> ProductDTO.fromEntity(product))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDTO getById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Risorsa non trovata")
        );

        return ProductDTO.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllById(List<Long> ids) {
        return productRepository
                .findAllById(ids)
                .stream()
                .map((Product res) -> ProductDTO.fromEntity(res))
                .collect(Collectors.toList());
    }

    @Transactional
    public void setStock (List<StockReductionDTO> stockReduction) {
        List<Product> products = productRepository
                .findAllById(stockReduction.stream().map(stock -> stock.productId()).toList());

        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        for (StockReductionDTO product : stockReduction) {
            Product productDB = productMap.get(product.productId());

            if (productDB == null)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prodotto non trovato");

            Integer stockReductionInt = product.quantity();

            if (productDB.getStockQuantity() < stockReductionInt)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Prodotti non sufficenti");


            productDB.setStockQuantity(productDB.getStockQuantity() - stockReductionInt);
        }
    }

    @Transactional
    public List<ProductDTO> getBySearchDescr(String description) {
        List<Long> ids = aiServiceClient.searchSimilarProductIds(description);
        Map<Long, Product> productMap = productRepository.findAllById(ids).stream().collect(Collectors.toMap(Product::getId, p -> p));

        return ids.stream()
                .filter(id -> productMap.containsKey(id))
                .map(id -> ProductDTO.fromEntity(productMap.get(id))).toList();
    }
}

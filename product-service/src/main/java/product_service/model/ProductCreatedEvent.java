package product_service.model;

import lombok.Data;
import product_service.entities.Product;

import java.math.BigDecimal;

@Data
public class ProductCreatedEvent {

    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private String category;

    public static ProductCreatedEvent fromEntity (Product product) {
        ProductCreatedEvent productCreatedEvent = new ProductCreatedEvent();

        productCreatedEvent.setId(product.getId());
        productCreatedEvent.setName(product.getName());
        productCreatedEvent.setCategory(product.getCategory());
        productCreatedEvent.setPrice(product.getPrice());
        productCreatedEvent.setDescription(product.getDescription());

        return productCreatedEvent;
    }

}

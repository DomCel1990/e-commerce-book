package product_service.model;

import lombok.Getter;
import lombok.Setter;
import product_service.entities.Product;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductDTO {
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stockQuantity;
    private String category;
    private String imageUrl;

    private Long id;

    public ProductDTO () {}

    public ProductDTO(String name, BigDecimal price, String description, Integer stockQuantity, String category, String imageUrl) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    public ProductDTO(String name, BigDecimal price, String description, Integer stockQuantity, String category, String imageUrl, Long id) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrl = imageUrl;
        this.id = id;
    }

    public static ProductDTO fromEntity(Product product) {
        return new ProductDTO(
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.getStockQuantity(),
                product.getCategory(),
                product.getImageUrl(),
                product.getId()
        );
    }

    public static Product dtoToEntity (ProductDTO productDTO) {
        Product product = new Product();
        product.setCategory(productDTO.getCategory());
        product.setDescription(productDTO.getDescription());
        product.setName(productDTO.getName());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setPrice(productDTO.getPrice());
        product.setImageUrl(productDTO.getImageUrl());

        return product;
    }
}

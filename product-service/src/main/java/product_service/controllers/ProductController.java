package product_service.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import product_service.model.ProductDTO;
import product_service.model.StockReductionDTO;
import product_service.services.ProductService;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct (@RequestBody ProductDTO productRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(productRequest));
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProduct () {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAllProduct());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getById(id));
    }

    @PostMapping("/betch")
    public ResponseEntity<List<ProductDTO>> getAllById(@RequestParam List<Long> ids) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAllById(ids));
    }

    @PostMapping("/reduce-stock")
    public ResponseEntity<String> setStock (@RequestBody List<StockReductionDTO> stockReductionDTOS) {
        productService.setStock(stockReductionDTOS);
        return ResponseEntity.status(HttpStatus.OK).body("OK");
    }

    @GetMapping("/search-ai")
    public ResponseEntity<List<ProductDTO>> getAllProduct(@RequestParam String description) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getBySearchDescr(description));
    }
}

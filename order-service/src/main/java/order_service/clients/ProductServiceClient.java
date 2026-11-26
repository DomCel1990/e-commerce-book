package order_service.clients;

import order_service.model.ProductDTO;
import order_service.model.StockReductionDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@FeignClient(name = "product-service", url = "http://product-service:8081")
public interface ProductServiceClient {

    @GetMapping("/products/{id}")
    Optional<ProductDTO> getProductById(@PathVariable Long id);

    @PostMapping("/products/betch")
    List<ProductDTO> getAllById(@RequestParam List<Long> ids);

    @PostMapping("/products/reduce-stock")
    void setStock (@RequestBody List<StockReductionDTO> stockReductionDTOS);
}

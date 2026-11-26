package order_service.controllers;

import jakarta.persistence.Entity;
import order_service.entities.Order;
import order_service.entities.OrderItem;
import order_service.model.OrderDTO;
import order_service.model.OrderRequestDTO;
import order_service.services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@RequestBody OrderRequestDTO orderDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrderAsync(orderDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getUrderById(id));
    }
}

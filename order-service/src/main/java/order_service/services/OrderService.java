package order_service.services;

import order_service.clients.AuthServiceClient;
import order_service.clients.ProductServiceClient;
import order_service.entities.Order;
import order_service.entities.OrderItem;
import order_service.model.*;
import order_service.repositories.OrderItemsRepository;
import order_service.repositories.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final AuthServiceClient authServiceClient;
    private final ProductServiceClient productServiceClient;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;


    public OrderService(OrderRepository orderRepository, OrderItemsRepository orderItemsRepository, AuthServiceClient authServiceClient, ProductServiceClient productServiceClient, KafkaTemplate kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.orderItemsRepository = orderItemsRepository;
        this.authServiceClient = authServiceClient;
        this.productServiceClient = productServiceClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional(readOnly = true)
    public OrderDTO getUrderById(Long id) {
        Order order = orderRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Risorsa non trovata"));

        return OrderDTO.fromEntity(order);
    }

    @Transactional
    public OrderDTO createOrder(OrderRequestDTO orderRequestDTO) {

        UserDTO userDTO = authServiceClient
                .getUserById(orderRequestDTO.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));


        List<Long> productsId = orderRequestDTO
                .getStockReductionDTOS()
                .stream()
                .map(item -> item.productId())
                .toList();

        List<ProductDTO> productDTOS = productServiceClient.getAllById(productsId);

        Map<Long, ProductDTO> productDTOMap = productDTOS
                .stream()
                .collect(Collectors.toMap(ProductDTO::id, Function.identity())
                );

        Order order = new Order();

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (StockReductionDTO stockReduction : orderRequestDTO.getStockReductionDTOS()) {
            ProductDTO productDTO = productDTOMap.get(stockReduction.productId());

            if (stockReduction.quantity() == null || stockReduction.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantità deve essere maggiore di zero");
            }

            if (productDTO == null)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prodotto non trovato");

            if(productDTO.stockQuantity() < stockReduction.quantity())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insufficente");

            orderItems.add(new OrderItem(order, productDTO.id(), productDTO.price(), stockReduction.quantity()));

            BigDecimal itemTotal = productDTO.price().multiply(BigDecimal.valueOf(stockReduction.quantity()));

            totalPrice = totalPrice.add(itemTotal);
        }
        order.setUserId(userDTO.id());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setTotalPrice(totalPrice);
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        productServiceClient.setStock(orderRequestDTO.getStockReductionDTOS());

        return OrderDTO.fromEntity(savedOrder);
    }

    @Transactional
    public OrderDTO createOrderAsync(OrderRequestDTO orderRequestDTO) {

        UserDTO userDTO = authServiceClient
                .getUserById(orderRequestDTO.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));


        List<Long> productsId = orderRequestDTO
                .getStockReductionDTOS()
                .stream()
                .map(item -> item.productId())
                .toList();

        List<ProductDTO> productDTOS = productServiceClient.getAllById(productsId);

        Map<Long, ProductDTO> productDTOMap = productDTOS
                .stream()
                .collect(Collectors.toMap(ProductDTO::id, Function.identity())
                );

        Order order = new Order();

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (StockReductionDTO stockReduction : orderRequestDTO.getStockReductionDTOS()) {
            ProductDTO productDTO = productDTOMap.get(stockReduction.productId());

            if (stockReduction.quantity() == null || stockReduction.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantità deve essere maggiore di zero");
            }

            if (productDTO == null)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prodotto non trovato");

            if(productDTO.stockQuantity() < stockReduction.quantity())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insufficente");

            orderItems.add(new OrderItem(order, productDTO.id(), productDTO.price(), stockReduction.quantity()));

            BigDecimal itemTotal = productDTO.price().multiply(BigDecimal.valueOf(stockReduction.quantity()));

            totalPrice = totalPrice.add(itemTotal);
        }
        order.setUserId(userDTO.id());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setTotalPrice(totalPrice);
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        // productServiceClient.setStock(orderRequestDTO.getStockReductionDTOS());

        OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();
        orderCreatedEvent.setOrderId(savedOrder.getId());
        orderCreatedEvent.setItems(orderRequestDTO.getStockReductionDTOS());

        // TO DO: SISTEMARE E GESTIRE LE ECCEZIONI DI CROLLO DI UN MS
        kafkaTemplate.send("order-events", String.valueOf(savedOrder.getId()), orderCreatedEvent);

        return OrderDTO.fromEntity(savedOrder);
    }
}

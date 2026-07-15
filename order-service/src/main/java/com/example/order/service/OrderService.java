package com.example.order.service;

import com.example.order.dto.OrderRequestDTO;
import com.example.order.entity.Order;
import com.example.order.exception.BadRequestException;
import com.example.order.exception.ResourceNotFoundException;
import com.example.order.exception.ServiceUnavailableException;
import com.example.order.repository.OrderRepository;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final DiscoveryClient discoveryClient;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate, DiscoveryClient discoveryClient) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.discoveryClient = discoveryClient;
    }

    public Order createOrder(OrderRequestDTO dto) {
        // 1. Validate quantity
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }

        // 2. Validate customer presence by querying customer-service using DiscoveryClient
        List<ServiceInstance> customerInstances = discoveryClient.getInstances("customer-service");
        if (customerInstances == null || customerInstances.isEmpty()) {
            throw new ServiceUnavailableException("Customer service is unavailable");
        }

        try {
            String customerUrl = "http://customer-service/api/v1/customers/" + dto.getCustomerId();
            Map<?, ?> customer = restTemplate.getForObject(customerUrl, Map.class);
            if (customer == null) {
                throw new ResourceNotFoundException("Customer not found with id: " + dto.getCustomerId());
            }
        } catch (Exception e) {
            throw new BadRequestException("Customer verification failed: " + e.getMessage());
        }

        // 3. Retrieve product details and price from product-service using DiscoveryClient
        List<ServiceInstance> productInstances = discoveryClient.getInstances("product-service");
        if (productInstances == null || productInstances.isEmpty()) {
            throw new ServiceUnavailableException("Product service is unavailable");
        }

        BigDecimal price;
        try {
            String productUrl = "http://product-service/api/v1/products/" + dto.getProductId();
            Map<?, ?> product = restTemplate.getForObject(productUrl, Map.class);
            if (product == null || !product.containsKey("price")) {
                throw new ResourceNotFoundException("Product not found with id: " + dto.getProductId());
            }
            Number priceVal = (Number) product.get("price");
            price = new BigDecimal(priceVal.toString());
        } catch (Exception e) {
            throw new BadRequestException("Product verification failed: " + e.getMessage());
        }

        // 4. Calculate totalAmount and save order
        BigDecimal totalAmount = price.multiply(new BigDecimal(dto.getQuantity()));

        Order order = new Order();
        order.setCustomerId(dto.getCustomerId());
        order.setProductId(dto.getProductId());
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");

        try {
            return orderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("Database save failed: " + e.getMessage());
        }
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }
}

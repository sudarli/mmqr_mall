package com.example.docker_compose_rest_spring_boot.service;

import com.example.docker_compose_rest_spring_boot.dto.OrderCreateRequest;
import com.example.docker_compose_rest_spring_boot.entity.CustomerOrder;
import com.example.docker_compose_rest_spring_boot.entity.Product;
import com.example.docker_compose_rest_spring_boot.repository.CustomerOrderRepository;
import com.example.docker_compose_rest_spring_boot.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CustomerOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final ProductRepository productRepository;

    public CustomerOrderService(CustomerOrderRepository customerOrderRepository,
                              ProductRepository productRepository) {
        this.customerOrderRepository = customerOrderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CustomerOrder createOrder(OrderCreateRequest request) {
        if (request.getProductId() == null) {
            throw new IllegalArgumentException("productId is required");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("email is required");
        }

        String trimmedEmail = request.getEmail().trim();
        if (!trimmedEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("email format is invalid");
        }

        if (request.getCountry() == null || request.getCountry().trim().isEmpty()) {
            throw new IllegalArgumentException("country is required");
        }
        if (request.getAmountMmk() == null || request.getAmountMmk() <= 0) {
            throw new IllegalArgumentException("amountMmk must be greater than 0");
        }
        if (!Boolean.TRUE.equals(request.getTermsAccepted())) {
            throw new IllegalArgumentException("termsAccepted must be true");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));

        if (!Boolean.TRUE.equals(product.getInStock())) {
            throw new IllegalArgumentException("Product is out of stock");
        }

        CustomerOrder order = new CustomerOrder();
        order.setProduct(product);
        order.setAmountMmk(request.getAmountMmk());
        order.setEmail(trimmedEmail);
        order.setCountry(request.getCountry().trim());
        order.setTermsAccepted(request.getTermsAccepted());
        order.setStatus("DRAFT");
        order.setCreatedAt(LocalDateTime.now());

        return customerOrderRepository.save(order);
    }
}
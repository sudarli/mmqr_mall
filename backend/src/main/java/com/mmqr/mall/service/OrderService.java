package com.mmqr.mall.service;

import com.mmqr.mall.dto.CreateOrderRequest;
import com.mmqr.mall.entity.CustomerOrder;
import com.mmqr.mall.entity.Product;
import com.mmqr.mall.repository.CustomerOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
public class OrderService {

    private static final Pattern EMAIL_RE =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final CustomerOrderRepository orderRepository;
    private final CatalogService catalogService;

    public OrderService(CustomerOrderRepository orderRepository, CatalogService catalogService) {
        this.orderRepository = orderRepository;
        this.catalogService = catalogService;
    }

    /**
     * Creates a DRAFT order. Rejects bad email, missing terms,
     * unknown product, or out-of-stock product.
     */
    @Transactional
    public CustomerOrder createOrder(CreateOrderRequest req) {
        String email = req.getEmail() == null ? "" : req.getEmail().trim();
        if (!EMAIL_RE.matcher(email).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid email is required.");
        }
        if (!Boolean.TRUE.equals(req.getTermsAccepted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Terms must be accepted.");
        }
        if (req.getProductId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required.");
        }

        Product product = catalogService.getProductEntity(req.getProductId());
        if (!Boolean.TRUE.equals(product.getInStock())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product is out of stock.");
        }

        CustomerOrder order = new CustomerOrder();
        order.setProduct(product);
        order.setAmountMmk(product.getPriceMmk());
        order.setEmail(email);
        order.setCountry(req.getCountry() == null || req.getCountry().trim().isEmpty()
                ? "Myanmar" : req.getCountry().trim());
        order.setTermsAccepted(true);
        order.setStatus(CustomerOrder.STATUS_DRAFT);
        order.setCreatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }
}

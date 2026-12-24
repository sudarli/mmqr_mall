package com.mmqr.mall.api;

import com.mmqr.mall.dto.CreateOrderRequest;
import com.mmqr.mall.entity.CustomerOrder;
import com.mmqr.mall.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Creates a DRAFT order. QR's payment flow takes over from here. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder create(@RequestBody CreateOrderRequest req) {
        return orderService.createOrder(req);
    }
}

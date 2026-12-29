package com.mmqr.api;

import com.mmqr.dto.OrderView;
import com.mmqr.entity.Payment;
import com.mmqr.service.PaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Returns the dynamic MMQR PNG for a draft order. */
    @GetMapping(value = "/{orderId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable Long orderId) {
        Payment payment = paymentService.getOrCreateQrPayment(orderId);
        byte[] png = paymentService.renderQrPng(payment.getQrPayload());
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(png);
    }

    /** Order + payment + PIN view used by the success page. */
    @GetMapping("/{orderId}")
    public OrderView order(@PathVariable Long orderId) {
        return paymentService.getOrderView(orderId);
    }

    /** Confirm payment: marks order PAID and records a demo PIN. */
    @PostMapping("/{orderId}/payment/confirm")
    public OrderView confirm(@PathVariable Long orderId,
                             @RequestParam(defaultValue = "false") boolean simulateFailure) {
        return paymentService.confirmPayment(orderId, simulateFailure);
    }

    /** Simulate a failed payment: payment FAILED, order stays unpaid. */
    @PostMapping("/{orderId}/payment/fail")
    public Payment fail(@PathVariable Long orderId) {
        return paymentService.failPayment(orderId);
    }

    /** Cancel: payment CANCELLED, order stays unpaid. */
    @PostMapping("/{orderId}/payment/cancel")
    public Payment cancel(@PathVariable Long orderId) {
        return paymentService.cancelPayment(orderId);
    }

    /** TEMPORARY: Reset order for testing - clears payment and pin records, sets order to DRAFT */
    @PostMapping("/{orderId}/reset")
    public String reset(@PathVariable Long orderId) {
        paymentService.resetOrder(orderId);
        return "Order " + orderId + " reset to DRAFT";
    }
}

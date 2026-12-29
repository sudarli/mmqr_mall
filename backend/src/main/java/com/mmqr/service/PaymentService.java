package com.mmqr.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.mmqr.dto.OrderView;
import com.mmqr.entity.CustomerOrder;
import com.mmqr.entity.Payment;
import com.mmqr.entity.PinDelivery;
import com.mmqr.entity.Product;
import com.mmqr.repository.CustomerOrderRepository;
import com.mmqr.repository.PaymentRepository;
import com.mmqr.repository.PinDeliveryRepository;
import com.mmqr.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private static final String QR_PREFIX = "MMQR|v1";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final PinDeliveryRepository pinDeliveryRepository;

    public PaymentService(CustomerOrderRepository orderRepository,
                          ProductRepository productRepository,
                          PaymentRepository paymentRepository,
                          PinDeliveryRepository pinDeliveryRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.pinDeliveryRepository = pinDeliveryRepository;
    }

    /**
     * Builds the dynamic MMQR payload for a DRAFT order and stores a PENDING payment row.
     * Payload embeds order id, product reference, amount and a unique nonce/timestamp,
     * so two orders never produce the same QR payload.
     */
    @Transactional
    public Payment getOrCreateQrPayment(Long orderId) {
        CustomerOrder order = getOrder(orderId);
        Payment existing = paymentRepository.findByOrderId(orderId).orElse(null);
        if ((existing != null && Payment.PAID.equals(existing.getStatus()))
                || "PAID".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already paid");
        }
        if (existing != null) {
            return existing;
        }
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setQrPayload(buildQrPayload(order));
        payment.setStatus(Payment.PENDING);
        return paymentRepository.save(payment);
    }

    public byte[] renderQrPng(String payload) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(payload, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate QR image", e);
        }
    }

    @Transactional
    public OrderView confirmPayment(Long orderId, boolean simulateFailure) {
        CustomerOrder order = getOrder(orderId);
        Payment payment = getOrCreateQrPayment(orderId);

        if (Payment.PAID.equals(payment.getStatus()) || "PAID".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already paid");
        }
        if (Payment.FAILED.equals(payment.getStatus()) || Payment.CANCELLED.equals(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment for this order was already closed");
        }

        if (simulateFailure) {
            payment.setStatus(Payment.FAILED);
            paymentRepository.save(payment);
            return toView(order, payment);
        }

        LocalDateTime now = LocalDateTime.now();
        payment.setStatus(Payment.PAID);
        payment.setPaidAt(now);
        paymentRepository.save(payment);

        order.setStatus("PAID");
        orderRepository.save(order);

        // Week 4: Uncomment to record PIN delivery
        // recordPin(orderId);

        return toView(order, payment);
    }

    /** Mark payment FAILED without touching the order status (stays unpaid). */
    @Transactional
    public Payment failPayment(Long orderId) {
        Payment payment = getOrCreateQrPayment(orderId);
        if (Payment.PAID.equals(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already paid");
        }
        payment.setStatus(Payment.FAILED);
        return paymentRepository.save(payment);
    }

    /** Mark payment CANCELLED without touching the order status. */
    @Transactional
    public Payment cancelPayment(Long orderId) {
        Payment payment = getOrCreateQrPayment(orderId);
        if (Payment.PAID.equals(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already paid");
        }
        payment.setStatus(Payment.CANCELLED);
        return paymentRepository.save(payment);
    }

    /** TEMPORARY: Reset order for testing - clears payment and pin records, sets order to DRAFT */
    @Transactional
    public void resetOrder(Long orderId) {
        CustomerOrder order = getOrder(orderId);
        order.setStatus("DRAFT");
        orderRepository.save(order);

        paymentRepository.deleteByOrderId(orderId);
        pinDeliveryRepository.deleteByOrderId(orderId);
    }

    public OrderView getOrderView(Long orderId) {
        CustomerOrder order = getOrder(orderId);
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return toView(order, payment);
    }

    private CustomerOrder getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId));
    }

    private OrderView toView(CustomerOrder order, Payment payment) {
        OrderView view = new OrderView();
        view.setOrderId(order.getId());
        view.setProductId(order.getProductId());
        view.setProductName(productRepository.findById(order.getProductId())
                .map(Product::getName)
                .orElse("Product #" + order.getProductId()));
        view.setAmountMmk(order.getAmountMmk());
        view.setEmail(order.getEmail());
        view.setCountry(order.getCountry());
        view.setOrderStatus(order.getStatus());
        if (payment != null) {
            view.setPaymentStatus(payment.getStatus());
            view.setQrPayload(payment.getQrPayload());
            view.setPaidAt(payment.getPaidAt());
        }
        List<OrderView.PinRecord> pins = pinDeliveryRepository.findByOrderId(order.getId()).stream()
                .map(p -> new OrderView.PinRecord(p.getChannel(), p.getPinCode(), p.getStatus()))
                .collect(Collectors.toList());
        view.setPins(pins);
        return view;
    }

    private void recordPin(Long orderId) {
        PinDelivery pin = new PinDelivery();
        pin.setOrderId(orderId);
        pin.setChannel(PinDelivery.CHANNEL_EMAIL);
        pin.setPinCode(generateDemoPin());
        pin.setStatus(PinDelivery.STATUS_RECORDED);
        pin.setCreatedAt(LocalDateTime.now());
        pinDeliveryRepository.save(pin);
    }

    private String buildQrPayload(CustomerOrder order) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int nonce = RANDOM.nextInt(900000) + 100000;
        return QR_PREFIX
                + "|order=" + order.getId()
                + "|product=" + order.getProductId()
                + "|amount=" + order.getAmountMmk()
                + "|ts=" + timestamp
                + "|n=" + nonce;
    }

    private String generateDemoPin() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
            if (i == 1 || i == 6) {
                sb.append('-');
            }
        }
        return sb.toString();
    }
}

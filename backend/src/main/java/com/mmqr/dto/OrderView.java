package com.mmqr.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderView {

    private Long orderId;
    private Long productId;
    private String productName;
    private BigDecimal amountMmk;
    private String email;
    private String country;
    private String orderStatus;
    private String paymentStatus;
    private String qrPayload;
    private LocalDateTime paidAt;
    private List<PinRecord> pins;

    public static class PinRecord {
        private String channel;
        private String pinCode;
        private String status;

        public PinRecord(String channel, String pinCode, String status) {
            this.channel = channel;
            this.pinCode = pinCode;
            this.status = status;
        }

        public String getChannel() {
            return channel;
        }

        public String getPinCode() {
            return pinCode;
        }

        public String getStatus() {
            return status;
        }
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getAmountMmk() {
        return amountMmk;
    }

    public void setAmountMmk(BigDecimal amountMmk) {
        this.amountMmk = amountMmk;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getQrPayload() {
        return qrPayload;
    }

    public void setQrPayload(String qrPayload) {
        this.qrPayload = qrPayload;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public List<PinRecord> getPins() {
        return pins;
    }

    public void setPins(List<PinRecord> pins) {
        this.pins = pins;
    }
}

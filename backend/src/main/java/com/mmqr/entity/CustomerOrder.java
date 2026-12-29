package com.mmqr.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Read-only view of the customer_order table owned by mall.
 * Column names must match the agreed week-1 schema:
 * id, product_id, amount_mmk, email, country, terms_accepted, status, created_at
 */
@Entity
@Table(name = "customer_order")
public class CustomerOrder {

    @Id
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "amount_mmk")
    private BigDecimal amountMmk;

    @Column(name = "email")
    private String email;

    @Column(name = "country")
    private String country;

    @Column(name = "terms_accepted")
    private Boolean termsAccepted;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public Boolean getTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(Boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

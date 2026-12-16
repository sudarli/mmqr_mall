package com.example.docker_compose_rest_spring_boot.dto;

import lombok.Data;

@Data
public class OrderCreateRequest {
    private Long productId;
    private Long amountMmk;
    private String email;
    private String country;
    private Boolean termsAccepted;
}
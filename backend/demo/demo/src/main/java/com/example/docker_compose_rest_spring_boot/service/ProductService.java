package com.example.docker_compose_rest_spring_boot.service;

import com.example.docker_compose_rest_spring_boot.entity.Product;
import com.example.docker_compose_rest_spring_boot.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getProducts(Long categoryId, String keyword) {
        return productRepository.searchProducts(categoryId, keyword);
    }
}
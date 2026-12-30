package com.mmqr.mall.service;

import com.mmqr.mall.dto.ProductResponse;
import com.mmqr.mall.entity.Category;
import com.mmqr.mall.entity.Product;
import com.mmqr.mall.repository.CategoryRepository;
import com.mmqr.mall.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Category> listCategories() {
        return categoryRepository.findAll();
    }

    public List<ProductResponse> listProducts(String search) {
        String q = (search == null || search.trim().isEmpty()) ? null : search.trim();
        return productRepository.search(q).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
        return toResponse(product);
    }

    public Product getProductEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setCategoryId(p.getCategory().getId());
        r.setCategoryName(p.getCategory().getName());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setPriceMmk(p.getPriceMmk());
        r.setInStock(p.getInStock());
        return r;
    }
}

package com.mmqr.mall.api;

import com.mmqr.mall.dto.ProductResponse;
import com.mmqr.mall.entity.Category;
import com.mmqr.mall.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalogService.listCategories();
    }

    @GetMapping("/products")
    public List<ProductResponse> products(@RequestParam(required = false) String search) {
        return catalogService.listProducts(search);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) {
        return catalogService.getProduct(id);
    }
}

package com.example.docker_compose_rest_spring_boot.repository;

import com.example.docker_compose_rest_spring_boot.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p JOIN FETCH p.category c " +
           "WHERE (:categoryId IS NULL OR c.id = :categoryId) " +
           "AND (:keyword IS NULL OR TRIM(:keyword) = '' " +
           "     OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY p.id ASC")
    List<Product> searchProducts(@Param("categoryId") Long categoryId,
                               @Param("keyword") String keyword);
}
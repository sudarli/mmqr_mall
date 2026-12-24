package com.mmqr.mall.repository;

import com.mmqr.mall.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE "
            + "(:search IS NULL OR :search = '' "
            + " OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "ORDER BY p.category.id, p.id")
    List<Product> search(@Param("search") String search);
}

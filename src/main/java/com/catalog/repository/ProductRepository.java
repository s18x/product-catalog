package com.catalog.repository;

import com.catalog.model.Product;
import com.redis.om.spring.repository.RedisDocumentRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends RedisDocumentRepository<Product, String> {
    List<Product> findByNameContaining(String name);

    List<Product> findByDescriptionContaining(String description);

    Optional<Product> findBySku(String sku);

    void deleteBySku(String sku);

    boolean existsBySku(String sku);
}

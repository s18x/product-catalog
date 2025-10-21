package com.catalog.repository;

import com.catalog.model.CartItem;
import com.redis.om.spring.repository.RedisDocumentRepository;

import java.util.List;
import java.util.Optional;


public interface CartItemRepository extends RedisDocumentRepository<CartItem, String> {
    List<CartItem> findByUserId(String userId);

    Optional<CartItem> findByUserIdAndProductSku(String userId, String productSku);
}
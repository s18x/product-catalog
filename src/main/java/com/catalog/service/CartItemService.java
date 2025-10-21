package com.catalog.service;

import com.catalog.model.CartItem;
import com.catalog.repository.CartItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartItemService {

    private final CartItemRepository repository;

    public CartItemService(CartItemRepository repository) {
        this.repository = repository;
    }

    public List<CartItem> getItemsForUser(String userId) {
        return repository.findByUserId(userId);
    }

    public void addOrUpdateItem(CartItem cartItem) {
        Optional<CartItem> optionalCartItem = repository.findByUserIdAndProductSku(cartItem.getUserId(), cartItem.getProductSku());
        if (optionalCartItem.isEmpty()) {
            repository.save(cartItem);
        } else {
            CartItem existingCartItem = optionalCartItem.get();
            existingCartItem.setAmount(existingCartItem.getAmount());
            existingCartItem.setTotalPrice(existingCartItem.getTotalPrice());
            repository.update(existingCartItem);
        }
    }

    public void deleteItem(CartItem cartItem) {
        Optional<CartItem> optional = repository.findByUserIdAndProductSku(cartItem.getUserId(), cartItem.getProductSku());
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Product not found: " + cartItem.getProductSku());
        }
        repository.deleteById(optional.get().getId());
    }

    public Map<String, List<CartItem>> findCartsWithSkuCountGreaterThan(int threshold) {
        List<CartItem> allItems = repository.findAll();
        Map<String, List<CartItem>> grouped = allItems.stream().collect(Collectors.groupingBy(CartItem::getUserId));
        return grouped.entrySet().stream().filter(e -> e.getValue().size() > threshold).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static String shorten(String desc) {
        if (desc.length() <= 64) return desc;
        return desc.substring(0, 61) + "...";
    }
}

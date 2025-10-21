package com.catalog.service;

import com.catalog.model.CartItem;
import com.catalog.repository.CartItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartItemServiceTest {

    @Mock
    private CartItemRepository repository;

    private CartItemService cartItemService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        cartItemService = new CartItemService(repository);
    }

    @Test
    void getItemsForUserShouldReturnItems() {
        CartItem item = new CartItem("id1", "user1", "sku1", "name", "desc", 2, BigDecimal.TEN);
        when(repository.findByUserId("user1")).thenReturn(List.of(item));

        List<CartItem> items = cartItemService.getItemsForUser("user1");

        assertEquals(1, items.size());
        assertEquals(item, items.get(0));
    }

    @Test
    void addOrUpdateItemShouldAddIfNotExists() {
        CartItem item = new CartItem("id1", "user1", "sku1", "name", "desc", 2, BigDecimal.TEN);
        when(repository.findByUserIdAndProductSku("user1", "sku1")).thenReturn(Optional.empty());

        cartItemService.addOrUpdateItem(item);

        verify(repository).save(item);
        verify(repository, never()).update((CartItem) any());
    }

    @Test
    void addOrUpdateItemShouldUpdateIfExists() {
        CartItem existing = new CartItem("id1", "user1", "sku1", "name", "desc", 2, BigDecimal.TEN);
        when(repository.findByUserIdAndProductSku("user1", "sku1")).thenReturn(Optional.of(existing));

        CartItem updated = new CartItem("id1", "user1", "sku1", "name", "desc", 3, BigDecimal.valueOf(30));
        cartItemService.addOrUpdateItem(updated);

        verify(repository).update(existing);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteItemShouldDeleteExistingItem() {
        CartItem item = new CartItem("id1", "user1", "sku1", "name", "desc", 2, BigDecimal.TEN);
        when(repository.findByUserIdAndProductSku("user1", "sku1")).thenReturn(Optional.of(item));

        cartItemService.deleteItem(item);

        verify(repository).deleteById(item.getId());
    }

    @Test
    void deleteItemShouldThrowIfNotFound() {
        CartItem item = new CartItem("id1", "user1", "sku1", "name", "desc", 2, BigDecimal.TEN);
        when(repository.findByUserIdAndProductSku("user1", "sku1")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cartItemService.deleteItem(item));
        assertTrue(ex.getMessage().contains("Product not found"));
    }

    @Test
    void findCartsWithSkuCountGreaterThanShouldFilterCorrectly() {
        CartItem item1 = new CartItem("id1", "user1", "sku1", "n1", "d1", 1, BigDecimal.TEN);
        CartItem item2 = new CartItem("id1", "user1", "sku2", "n2", "d2", 1, BigDecimal.TEN);
        CartItem item3 = new CartItem("id1", "user2", "sku3", "n3", "d3", 1, BigDecimal.TEN);
        when(repository.findAll()).thenReturn(List.of(item1, item2, item3));

        Map<String, List<CartItem>> result = cartItemService.findCartsWithSkuCountGreaterThan(1);

        assertEquals(1, result.size());
        assertTrue(result.containsKey("user1"));
        assertEquals(2, result.get("user1").size());
    }

    @Test
    void shortenShouldReturnOriginalIfShort() {
        String text = "short description";
        assertEquals(text, CartItemService.shorten(text));
    }

    @Test
    void shortenShouldTruncateLongText() {
        String text = "This is a very long description that exceeds sixty-four characters in total length.";
        String shortened = CartItemService.shorten(text);
        assertEquals(64, shortened.length());
        assertTrue(shortened.endsWith("..."));
    }
}

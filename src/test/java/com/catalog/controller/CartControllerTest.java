package com.catalog.controller;

import com.catalog.model.CartItem;
import com.catalog.model.Product;
import com.catalog.service.CartItemService;
import com.catalog.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartControllerTest {

    @Mock
    private CartItemService cartItemService;

    @Mock
    private ProductService productService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    private CartController cartController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        cartController = new CartController(cartItemService, productService);
        when(request.getSession()).thenReturn(session);
    }

    @Test
    void addToCartShouldAddNewItem() {
        String id = "id1";
        String sku = "sku1";
        int amount = 2;
        String userId = "user1";
        when(session.getAttribute("userId")).thenReturn(userId);
        when(session.getAttribute("cart")).thenReturn(new ArrayList<>());

        Product product = new Product(id, sku, "Product1", "Desc1", BigDecimal.valueOf(10));
        when(productService.findBySku(sku)).thenReturn(Optional.of(product));

        ResponseEntity<Map<String, Object>> response = cartController.addToCart(sku, amount, request);

        assertEquals(200, response.getStatusCode().value());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.get("size"));

        verify(session).setAttribute(eq("cart"), any(List.class));
    }

    @Test
    void addToCartShouldUpdateExistingItem() {
        String id = "id1";
        String sku = "sku1";
        int amount = 3;
        String userId = "user1";

        CartItem existing = new CartItem(userId, sku, "Product1", "Desc1", 2, BigDecimal.valueOf(20));
        List<CartItem> cart = new ArrayList<>();
        cart.add(existing);

        when(session.getAttribute("userId")).thenReturn(userId);
        when(session.getAttribute("cart")).thenReturn(cart);

        Product product = new Product(id, sku, "Product1", "Desc1", BigDecimal.valueOf(10));
        when(productService.findBySku(sku)).thenReturn(Optional.of(product));

        ResponseEntity<Map<String, Object>> response = cartController.addToCart(sku, amount, request);

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        List<CartItem> updatedCart = (List<CartItem>) body.get("cart");
        assertEquals(1, updatedCart.size());
        assertEquals(5, updatedCart.get(0).getAmount());
        assertEquals(BigDecimal.valueOf(50), updatedCart.get(0).getTotalPrice());
    }

    @Test
    void addToCartShouldThrowWhenProductNotFound() {
        String sku = "missing";
        when(session.getAttribute("cart")).thenReturn(new ArrayList<>()); // <-- avoid NPE
        when(productService.findBySku(sku)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartController.addToCart(sku, 1, request));

        assertTrue(ex.getMessage().contains("Product not found"));
    }

    @Test
    void removeFromCartShouldRemoveItem() {
        String sku = "sku1";
        CartItem item1 = new CartItem("user1", "sku1", "Product1", "Desc", 2, BigDecimal.valueOf(20));
        CartItem item2 = new CartItem("user1", "sku2", "Product2", "Desc2", 1, BigDecimal.valueOf(10));
        List<CartItem> cart = new ArrayList<>();
        cart.add(item1);
        cart.add(item2);

        when(session.getAttribute("cart")).thenReturn(cart);

        ResponseEntity<Map<String, Object>> response = cartController.removeFromCart(sku, request);

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.get("size"));

        verify(session).setAttribute(eq("cart"), any(List.class));
    }

    @Test
    void getCartShouldReturnCart() {
        List<CartItem> cart = new ArrayList<>();
        when(session.getAttribute("cart")).thenReturn(cart);

        ResponseEntity<List<CartItem>> response = cartController.getCart(request);

        assertEquals(200, response.getStatusCode().value());
        assertSame(cart, response.getBody());
    }

    @Test
    void searchCartShouldReturnFilteredItems() {
        CartItem item1 = new CartItem("user1", "sku1", "Apple", "Red fruit", 1, BigDecimal.TEN);
        CartItem item2 = new CartItem("user1", "sku2", "Banana", "Yellow fruit", 2, BigDecimal.valueOf(20));
        List<CartItem> cart = List.of(item1, item2);
        when(session.getAttribute("cart")).thenReturn(cart);

        ResponseEntity<List<CartItem>> response = cartController.searchCart(request, "Apple");

        List<CartItem> result = response.getBody();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(item1, result.get(0));
    }

    @Test
    void cartsWithManyProductsShouldReturnCountAndMap() {
        Map<String, List<CartItem>> cartsMap = Map.of("user1", List.of(new CartItem("user1", "sku1", "P1", "", 1, BigDecimal.TEN)));
        when(cartItemService.findCartsWithSkuCountGreaterThan(10)).thenReturn(cartsMap);

        ResponseEntity<Map<String, Object>> response = cartController.cartsWithManyProducts();

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(1, body.get("count"));
        assertEquals(cartsMap, body.get("carts"));
    }
}

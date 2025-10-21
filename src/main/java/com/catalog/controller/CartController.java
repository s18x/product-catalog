package com.catalog.controller;

import com.catalog.aop.AdminRequired;
import com.catalog.aop.LoginRequired;
import com.catalog.model.CartItem;
import com.catalog.model.Product;
import com.catalog.service.CartItemService;
import com.catalog.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@LoginRequired
public class CartController {
    private final CartItemService cartItemService;
    private final ProductService productService;

    public CartController(CartItemService cartItemService, ProductService productService) {
        this.cartItemService = cartItemService;
        this.productService = productService;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam String sku, @RequestParam int amount, HttpServletRequest req) {
        HttpSession session = req.getSession();
        String user = (String) session.getAttribute("userId");
        List<CartItem> existingCart = getCartFromSession(req);
        List<CartItem> newCart = new ArrayList<>(existingCart);
        Optional<Product> optionalProduct = productService.findBySku(sku);
        if (optionalProduct.isEmpty()) {
            throw new IllegalArgumentException("Product not found: " + sku);
        }
        Product product = optionalProduct.get();
        CartItem existing = newCart.stream().filter(i -> i.getProductSku().equals(sku)).findFirst().orElse(null);
        if (existing == null) {
            existing = new CartItem(user, sku, product.getName(), product.getDescription() == null ? "" : CartItemService.shorten(product.getDescription()), amount, product.getPrice().multiply(BigDecimal.valueOf(amount)));
            newCart.add(existing);
        } else {
            existing.setAmount(existing.getAmount() + amount);
            existing.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(existing.getAmount())));
        }
        session.setAttribute("cart", newCart);
        return ResponseEntity.ok(Map.of("size", newCart.size(), "cart", newCart));
    }

    @PostMapping("/remove")
    public ResponseEntity<Map<String, Object>> removeFromCart(@RequestParam String sku, HttpServletRequest req) {
        HttpSession session = req.getSession();
        List<CartItem> existingCart = getCartFromSession(req);
        List<CartItem> newCart = existingCart.stream().filter(i -> !i.getProductSku().equals(sku)).collect(Collectors.toList());
        session.setAttribute("cart", newCart);
        return ResponseEntity.ok(Map.of("size", newCart.size()));
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItem>> getCart(HttpServletRequest req) {
        List<CartItem> cart = getCartFromSession(req);
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CartItem>> searchCart(HttpServletRequest req, @RequestParam String q) {
        List<CartItem> cart = getCart(req).getBody();
        if (cart == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cart.stream().filter(i -> i.getName().contains(q) || i.getDescription().contains(q)).collect(Collectors.toList()));
    }

    @AdminRequired
    @GetMapping("/admin/carts-with-many-products")
    public ResponseEntity<Map<String, Object>> cartsWithManyProducts() {
        Map<String, List<CartItem>> found = cartItemService.findCartsWithSkuCountGreaterThan(10);
        return ResponseEntity.ok(Map.of("count", found.size(), "carts", found));
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getCartFromSession(HttpServletRequest req) {
        HttpSession session = req.getSession();
        return (List<CartItem>) session.getAttribute("cart");
    }
}
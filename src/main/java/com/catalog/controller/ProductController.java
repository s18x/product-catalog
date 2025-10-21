package com.catalog.controller;

import com.catalog.aop.LoginRequired;
import com.catalog.model.Product;
import com.catalog.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@LoginRequired
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product p) {
        return ResponseEntity.ok(service.create(p));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<Product>> createBulk(@RequestBody List<Product> products) {
        List<Product> created = service.createAll(products);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{sku}")
    public ResponseEntity<Product> get(@PathVariable String sku) {
        return service.findBySku(sku).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{sku}")
    public ResponseEntity<Product> update(@PathVariable String sku, @RequestBody Product p) {
        return ResponseEntity.ok(service.update(p));
    }

    @DeleteMapping("/{sku}")
    public ResponseEntity<Void> delete(@PathVariable String sku) {
        service.delete(sku);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/name")
    public ResponseEntity<List<Product>> findByName(@RequestParam String q) {
        return ResponseEntity.ok(service.findByName(q));
    }

    @GetMapping("/search/description")
    public ResponseEntity<List<Product>> findByDescription(@RequestParam String q) {
        return ResponseEntity.ok(service.findByDescription(q));
    }

    @GetMapping
    public ResponseEntity<List<Product>> all() {
        return ResponseEntity.ok(service.findAll());
    }
}

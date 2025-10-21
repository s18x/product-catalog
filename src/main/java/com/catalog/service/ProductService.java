package com.catalog.service;

import com.catalog.model.Product;
import com.catalog.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product create(Product p) {
        if (repo.findBySku(p.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists: " + p.getSku());
        }
        return repo.save(p);
    }

    public List<Product> createAll(List<Product> products) {
        if (products.stream().anyMatch(p -> repo.findBySku(p.getSku()).isPresent())) {
            throw new IllegalArgumentException("SKU already exists!");
        }
        return repo.saveAll(products);
    }

    public Optional<Product> findBySku(String sku) {
        return repo.findBySku(sku);
    }

    public List<Product> findByName(String query) {
        return repo.findByNameContaining(query);
    }

    public List<Product> findByDescription(String query) {
        return repo.findByDescriptionContaining(query);
    }

    public Product update(Product p) {
        if (!repo.existsBySku(p.getSku())) {
            throw new IllegalArgumentException("Product not found: " + p.getSku());
        }
        return repo.save(p);
    }

    public void delete(String sku) {
        repo.deleteBySku(sku);
    }

    public List<Product> findAll() {
        return repo.findAll();
    }
}

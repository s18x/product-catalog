package com.catalog.controller;

import com.catalog.model.Product;
import com.catalog.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    private ProductController productController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        productController = new ProductController(productService);
    }

    @Test
    void createShouldReturnCreatedProduct() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(productService.create(p)).thenReturn(p);

        ResponseEntity<Product> response = productController.create(p);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(p, response.getBody());
        verify(productService).create(p);
    }

    @Test
    void createBulkShouldReturnCreatedProducts() {
        List<Product> products = List.of(
                new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN),
                new Product("id1", "sku2", "Name2", "Desc2", BigDecimal.valueOf(20))
        );
        when(productService.createAll(products)).thenReturn(products);

        ResponseEntity<List<Product>> response = productController.createBulk(products);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(products, response.getBody());
        verify(productService).createAll(products);
    }

    @Test
    void getShouldReturnProductIfFound() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(productService.findBySku("sku1")).thenReturn(Optional.of(p));

        ResponseEntity<Product> response = productController.get("sku1");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(p, response.getBody());
    }

    @Test
    void getShouldReturnNotFoundIfMissing() {
        when(productService.findBySku("missing")).thenReturn(Optional.empty());

        ResponseEntity<Product> response = productController.get("missing");

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }

    @Test
    void updateShouldReturnUpdatedProduct() {
        Product p = new Product("id1", "sku1", "UpdatedName", "UpdatedDesc", BigDecimal.valueOf(15));
        when(productService.update(p)).thenReturn(p);

        ResponseEntity<Product> response = productController.update("sku1", p);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(p, response.getBody());
        verify(productService).update(p);
    }

    @Test
    void deleteShouldCallServiceAndReturnNoContent() {
        ResponseEntity<Void> response = productController.delete("sku1");

        assertEquals(204, response.getStatusCode().value());
        verify(productService).delete("sku1");
    }

    @Test
    void findByNameShouldReturnProducts() {
        List<Product> products = List.of(new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN));
        when(productService.findByName("Name1")).thenReturn(products);

        ResponseEntity<List<Product>> response = productController.findByName("Name1");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(products, response.getBody());
    }

    @Test
    void findByDescriptionShouldReturnProducts() {
        List<Product> products = List.of(new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN));
        when(productService.findByDescription("Desc1")).thenReturn(products);

        ResponseEntity<List<Product>> response = productController.findByDescription("Desc1");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(products, response.getBody());
    }

    @Test
    void allShouldReturnAllProducts() {
        List<Product> products = List.of(
                new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN),
                new Product("id1", "sku2", "Name2", "Desc2", BigDecimal.valueOf(20))
        );
        when(productService.findAll()).thenReturn(products);

        ResponseEntity<List<Product>> response = productController.all();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(products, response.getBody());
    }
}

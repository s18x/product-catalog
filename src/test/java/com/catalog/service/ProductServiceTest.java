package com.catalog.service;

import com.catalog.model.Product;
import com.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository repo;

    private ProductService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ProductService(repo);
    }

    @Test
    void createShouldSaveProductIfSkuDoesNotExist() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(repo.findBySku("sku1")).thenReturn(Optional.empty());
        when(repo.save(p)).thenReturn(p);

        Product result = service.create(p);

        assertEquals(p, result);
        verify(repo).save(p);
    }

    @Test
    void createShouldThrowIfSkuExists() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(repo.findBySku("sku1")).thenReturn(Optional.of(p));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(p));
        assertTrue(ex.getMessage().contains("SKU already exists"));
        verify(repo, never()).save(any());
    }

    @Test
    void createAllShouldSaveAllIfSkusDoNotExist() {
        Product p1 = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        Product p2 = new Product("id1", "sku2", "Name2", "Desc2", BigDecimal.valueOf(20));
        List<Product> products = List.of(p1, p2);

        when(repo.findBySku("sku1")).thenReturn(Optional.empty());
        when(repo.findBySku("sku2")).thenReturn(Optional.empty());
        when(repo.saveAll(products)).thenReturn(products);

        List<Product> result = service.createAll(products);

        assertEquals(products, result);
        verify(repo).saveAll(products);
    }

    @Test
    void createAllShouldThrowIfAnySkuExists() {
        Product p1 = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        Product p2 = new Product("id1", "sku2", "Name2", "Desc2", BigDecimal.valueOf(20));
        List<Product> products = List.of(p1, p2);

        when(repo.findBySku("sku1")).thenReturn(Optional.of(p1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createAll(products));
        assertTrue(ex.getMessage().contains("SKU already exists"));
        verify(repo, never()).saveAll(any());
    }

    @Test
    void findBySkuShouldReturnOptional() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(repo.findBySku("sku1")).thenReturn(Optional.of(p));

        Optional<Product> result = service.findBySku("sku1");

        assertTrue(result.isPresent());
        assertEquals(p, result.get());
    }

    @Test
    void findByNameShouldReturnProducts() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(repo.findByNameContaining("Name1")).thenReturn(List.of(p));

        List<Product> result = service.findByName("Name1");

        assertEquals(1, result.size());
        assertEquals(p, result.get(0));
    }

    @Test
    void findByDescriptionShouldReturnProducts() {
        Product p = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        when(repo.findByDescriptionContaining("Desc1")).thenReturn(List.of(p));

        List<Product> result = service.findByDescription("Desc1");

        assertEquals(1, result.size());
        assertEquals(p, result.get(0));
    }

    @Test
    void updateShouldSaveIfExists() {
        Product p = new Product("id1", "sku1", "UpdatedName", "UpdatedDesc", BigDecimal.valueOf(15));
        when(repo.existsBySku("sku1")).thenReturn(true);
        when(repo.save(p)).thenReturn(p);

        Product result = service.update(p);

        assertEquals(p, result);
        verify(repo).save(p);
    }

    @Test
    void updateShouldThrowIfNotExists() {
        Product p = new Product("id1", "sku1", "UpdatedName", "UpdatedDesc", BigDecimal.valueOf(15));
        when(repo.existsBySku("sku1")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(p));
        assertTrue(ex.getMessage().contains("Product not found"));
        verify(repo, never()).save(any());
    }

    @Test
    void deleteShouldCallRepoDeleteBySku() {
        service.delete("sku1");

        verify(repo).deleteBySku("sku1");
    }

    @Test
    void findAllShouldReturnAllProducts() {
        Product p1 = new Product("id1", "sku1", "Name1", "Desc1", BigDecimal.TEN);
        Product p2 = new Product("id1", "sku2", "Name2", "Desc2", BigDecimal.valueOf(20));
        when(repo.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals(p1, result.get(0));
        assertEquals(p2, result.get(1));
    }
}

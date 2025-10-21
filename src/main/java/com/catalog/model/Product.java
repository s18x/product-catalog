package com.catalog.model;

import com.redis.om.spring.annotations.Document;
import com.redis.om.spring.annotations.Indexed;
import com.redis.om.spring.annotations.Searchable;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Document
public class Product {
    @Id
    private String id; // Redis OM sets id
    @Indexed
    private String sku;
    @Searchable
    private String name;
    @Searchable
    private String description;
    private BigDecimal price;
}

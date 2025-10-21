package com.catalog.model;

import com.redis.om.spring.annotations.Document;
import com.redis.om.spring.annotations.Indexed;
import com.redis.om.spring.annotations.Searchable;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Data
@AllArgsConstructor
@Document
public class CartItem implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    private String id;
    @Indexed
    private String userId;
    @Indexed
    private String productSku;
    @Searchable
    private String name;
    @Searchable
    private String description;
    private int amount;
    private BigDecimal totalPrice;

    public CartItem(String userId, String productSku, String name, String description, int amount, BigDecimal totalPrice) {
        this.userId = userId;
        this.productSku = productSku;
        this.name = name;
        this.description = description;
        this.amount = amount;
        this.totalPrice = totalPrice;
    }

    public CartItem() {
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return Objects.equals(userId, cartItem.userId) && Objects.equals(productSku, cartItem.productSku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, productSku);
    }
}

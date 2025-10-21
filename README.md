# Product Catalog

## Overview
Product catalog + Redis session store. Products persisted as RedisJSON via redis-om-spring. Sessions stored in Redis (hashes) via Spring Session. Sessions expire after 5 minutes. Shopping cart stored in session and archived on session expiry.

## Requirements
- Docker & Docker Compose
- Java 17 (for local builds)

## Run (Docker Compose)
1. Build the jar:
   ./gradlew clean build
2. Start with Docker Compose:
   docker-compose up --build

This starts Redis Stack (with JSON + Search) and the app on port 8080.

## Endpoints (examples)

- AuthController:
  - Login
    - curl -X POST "http://localhost:8080/api/auth/login" \
       -d "username=john" \
       -c cookies.txt 
  - Logout
    - curl -X POST "http://localhost:8080/api/auth/logout" \
      -b cookies.

- ProductController:
  - Create product:
    - curl -X POST "http://localhost:8080/api/products" \
    -H "Content-Type: application/json" \
    -d '{"id":"id1","sku":"sku1","name":"Product1","description":"Desc1","price":10.0}'
  - Bulk create products:
    - curl -X POST "http://localhost:8080/api/products/bulk" \
      -H "Content-Type: application/json" \
      -d '[{"id":"id1","sku":"sku1","name":"Product1","description":"Desc1","price":10.0},
      {"id":"id1","sku":"sku2","name":"Product2","description":"Desc2","price":20.0}]'
  - Get product by SKU
    - curl -X GET "http://localhost:8080/api/products/sku1"
  - Update product
    - curl -X PUT "http://localhost:8080/api/products/sku1" \
      -H "Content-Type: application/json" \
      -d '{"id":"id1","sku":"sku1","name":"UpdatedName","description":"UpdatedDesc","price":15.0}'
  - Delete product
    - curl -X DELETE "http://localhost:8080/api/products/sku1"
  - Search products by name
    - curl -X GET "http://localhost:8080/api/products/search/name?q=Product"
  - Search products by description
    - curl -X GET "http://localhost:8080/api/products/search/description?q=Desc"
  - List all products
    - curl -X GET "http://localhost:8080/api/products/search/description?q=Desc"

- CartController:
  - Add to cart
    - curl -X POST "http://localhost:8080/api/cart/add" \
      -b cookies.txt \
      -d "sku=sku1&amount=2"
  - Remove from cart
    - curl -X POST "http://localhost:8080/api/cart/remove" \
      -b cookies.txt \
      -d "sku=sku1"
  - Get cart items
    - curl -X GET "http://localhost:8080/api/cart/items" \
      -b cookies.txt
  - Search cart
    - curl -X GET "http://localhost:8080/api/cart/search?q=Product" \
      -b cookies.txt
  - Admin: Carts with many products
    - curl -X GET "http://localhost:8080/api/cart/admin/carts-with-many-products" \
      -b cookies.txt

## Notes
- Redis UI available on port 8001
- Debugging available on port 5005
- Sample products available in products.json in resources

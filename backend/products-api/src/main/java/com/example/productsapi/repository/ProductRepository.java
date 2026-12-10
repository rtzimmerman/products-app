package com.example.productsapi.repository;

import com.example.productsapi.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory product store seeded with mock data. Nothing is persisted:
 * products created at runtime are lost when the application restarts.
 */
@Repository
public class ProductRepository {

    private static final List<String> MOCK_PRODUCT_NAMES =
            List.of("Safety Glasses", "Work Gloves", "Cordless Drill");

    private final Map<Long, Product> products = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ProductRepository() {
        MOCK_PRODUCT_NAMES.forEach(name -> save(new Product(null, name)));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    /** Always stores a new product with a generated id; any id on the input is ignored. */
    public Product save(Product product) {
        Product saved = new Product(nextId.getAndIncrement(), product.getName());
        products.put(saved.getId(), saved);
        return saved;
    }
}

package com.example.productsapi.repository;

import com.example.productsapi.model.Product;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRepositoryTests {

    @Test
    void concurrentSavesNeverLoseOrOverwriteProducts() throws Exception {
        ProductRepository repository = new ProductRepository();
        int seeded = repository.findAll().size();
        int threads = 8;
        int savesPerThread = 250;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        try {
            for (int t = 0; t < threads; t++) {
                pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < savesPerThread; i++) {
                        repository.save(new Product(null, "P"));
                    }
                    return null;
                });
            }
            start.countDown();
            pool.shutdown();
            assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }

        List<Product> all = repository.findAll();
        int expected = seeded + threads * savesPerThread;
        assertEquals(expected, all.size());
        assertEquals(expected, all.stream().map(Product::getId).distinct().count());
    }
}

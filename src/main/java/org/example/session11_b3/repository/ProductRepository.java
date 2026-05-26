package org.example.session11_b3.repository;

import org.example.session11_b3.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);
    Product save(Product product);
    Product update(Product product);
    Product delete(Product product);
    List<Product> findAll();
}

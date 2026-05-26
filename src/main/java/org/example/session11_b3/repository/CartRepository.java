package org.example.session11_b3.repository;

import org.example.session11_b3.model.ShoppingCart;

import java.util.List;
import java.util.Optional;

public interface CartRepository {
    Optional<ShoppingCart> findByUserId(String userId);
    ShoppingCart save(ShoppingCart cart);
    ShoppingCart addProductToCart(ShoppingCart cart);
    ShoppingCart updateProductQuantity(ShoppingCart cart);
    ShoppingCart removeProductFromCart(ShoppingCart cart);
    List<ShoppingCart> findAll();
}

package org.example.session11_b3.service;

import org.example.session11_b3.model.CartItem;
import org.example.session11_b3.model.Product;
import org.example.session11_b3.model.ShoppingCart;
import org.example.session11_b3.repository.CartRepository;
import org.example.session11_b3.repository.ProductRepository;

import java.util.ArrayList;
import java.util.Optional;

public class ShoppingCartService {
    private ProductRepository productRepository;
    private CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }
    public void addProductToCart(String userId, String productId, int quantity) {
        if(quantity<0){
            throw new IllegalArgumentException("số lượng phải lớn hơn 0");
        }
        Product product = productRepository.findById(productId).orElse(null);
        if(product == null){
            throw new IllegalArgumentException("sản phẩm không tồn tại");
        }
        if(quantity >product.getStock()){
            throw new IllegalArgumentException("số lượng vượt quá số lượng tồn kho");
        }
        ShoppingCart cart = cartRepository.findByUserId(userId).orElse(new ShoppingCart(new ArrayList<>(), userId));
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();
        if(existingItem.isPresent()){
            int newQuantity = existingItem.get().getQuantity() + quantity;
            if(newQuantity > product.getStock()){
                throw new IllegalArgumentException("số lượng vượt quá số lượng tồn kho");
            }
            existingItem.get().setQuantity(newQuantity);
        }else{
            cart.getItems().add(new CartItem(productId, quantity));
        }
        cartRepository.save(cart);
    }
    public void updateProductQuantity(String userId, String productId, int quantity) {
        if(quantity <=0){
            throw new IllegalArgumentException("số lượng phải lớn hơn 0");
        }
        Product product = productRepository.findById(productId).orElse(null);
        if(product == null){
            throw new IllegalArgumentException("sản phẩm không tồn tại");
        }
        ShoppingCart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("giỏ hàng không tồn tại"));
        CartItem item = cart.getItems()                .stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("sản phẩm không có trong giỏ hàng"));
        item.setQuantity(quantity);
        cartRepository.save(cart);
    }
    public void removeProductFromCart(String userId, String productId) {
            ShoppingCart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("giỏ hàng không tồn tại"));
            cart.getItems().removeIf(item -> item.getProductId().equals(productId));
            cartRepository.save(cart);
    }
}

package org.example.session11_b3.model;

import java.util.List;

public class ShoppingCart {
    private String userId;
    private List<CartItem> items;

    public ShoppingCart(List<CartItem> items, String userId) {
        this.items = items;
        this.userId = userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}

package com.inventory.service;

import com.inventory.model.CartItem;
import com.inventory.model.product.Product;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CartService {
    private static CartService instance;
    private final ObservableList<CartItem> items = FXCollections.observableArrayList();
    private final IntegerProperty itemCount = new SimpleIntegerProperty(0);

    private CartService() {}

    public static CartService getInstance() {
        if (instance == null) instance = new CartService();
        return instance;
    }

    public void addToCart(Product product, int qty) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + qty);
                updateCount();
                return;
            }
        }
        items.add(new CartItem(product, qty));
        updateCount();
    }

    public void removeFromCart(CartItem item) {
        items.remove(item);
        updateCount();
    }

    public void updateQuantity(CartItem item, int qty) {
        if (qty <= 0) removeFromCart(item);
        else { item.setQuantity(qty); updateCount(); }
    }

    public void clear() {
        items.clear();
        updateCount();
    }

    private void updateCount() {
        itemCount.set(items.stream().mapToInt(CartItem::getQuantity).sum());
    }

    public ObservableList<CartItem> getItems() { return items; }
    public IntegerProperty itemCountProperty() { return itemCount; }
    public int getItemCount() { return itemCount.get(); }

    public double getTotalCost() {
        return items.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    public double getTotalWeight() {
        return items.stream().mapToDouble(CartItem::getTotalWeight).sum();
    }
}

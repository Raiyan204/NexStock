package com.inventory.service;

import com.inventory.data.DataStore;
import com.inventory.model.CartItem;
import com.inventory.model.DeliveryRecord;
import java.util.List;

public class DeliveryService {
    private static DeliveryService instance;

    private DeliveryService() {}

    public static DeliveryService getInstance() {
        if (instance == null) instance = new DeliveryService();
        return instance;
    }

    // Overload 1: Bangladesh delivery (domestic)
    public double calculateDeliveryCost(double totalWeightKg, boolean isBangladesh) {
        if (isBangladesh) {
            double cost = 2.0;
            if (totalWeightKg > 2.0) cost += 1.0;
            return cost;
        } else {
            double cost = 15.0;
            if (totalWeightKg > 2.0) {
                cost += Math.ceil(totalWeightKg - 2.0) * 10.0;
            }
            return cost;
        }
    }

    // Overload 2: By country string
    public double calculateDeliveryCost(double totalWeightKg, String country) {
        boolean isBd = "Bangladesh".equalsIgnoreCase(country.trim());
        return calculateDeliveryCost(totalWeightKg, isBd);
    }

    // Overload 3: From list of items + country
    public double calculateDeliveryCost(List<CartItem> items, String country) {
        double totalWeight = items.stream().mapToDouble(CartItem::getTotalWeight).sum();
        return calculateDeliveryCost(totalWeight, country);
    }

    public DeliveryRecord processDelivery(String address, String city, String country,
                                          List<CartItem> items, String deliveredBy) {
        // Deduct inventory
        for (CartItem item : items) {
            DataStore.getInstance().updateProductQuantity(
                item.getProduct().getId(), -item.getQuantity());
        }
        double cost = calculateDeliveryCost(items, country);
        double totalWeight = items.stream().mapToDouble(CartItem::getTotalWeight).sum();
        DeliveryRecord record = new DeliveryRecord(address, city, country, items, cost, totalWeight, deliveredBy);
        DataStore.getInstance().addDelivery(record);
        CartService.getInstance().clear();
        return record;
    }

    public String getDeliveryBreakdown(double totalWeightKg, String country) {
        boolean isBd = "Bangladesh".equalsIgnoreCase(country.trim());
        if (isBd) {
            String breakdown = "Base charge: $2.00";
            if (totalWeightKg > 2.0) breakdown += " + Extra weight: $1.00";
            return breakdown;
        } else {
            double extra = 0;
            if (totalWeightKg > 2.0) extra = Math.ceil(totalWeightKg - 2.0) * 10.0;
            String breakdown = "Base charge: $15.00";
            if (extra > 0) breakdown += String.format(" + Extra weight: $%.2f", extra);
            return breakdown;
        }
    }
}

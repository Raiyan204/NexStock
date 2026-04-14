package com.inventory.model;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public class DeliveryRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private String deliveryId;
    private String address;
    private String city;
    private String country;
    private List<CartItem> items;
    private double deliveryCost;
    private double totalWeight;
    private String timestamp;
    private String deliveredBy;

    public DeliveryRecord() {}

    public DeliveryRecord(String address, String city, String country,
                          List<CartItem> items, double deliveryCost,
                          double totalWeight, String deliveredBy) {
        this.deliveryId = "DEL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.address = address;
        this.city = city;
        this.country = country;
        this.items = items;
        this.deliveryCost = deliveryCost;
        this.totalWeight = totalWeight;
        this.deliveredBy = deliveredBy;
        this.timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getDeliveryId() { return deliveryId; }
    public void setDeliveryId(String deliveryId) { this.deliveryId = deliveryId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public double getDeliveryCost() { return deliveryCost; }
    public void setDeliveryCost(double deliveryCost) { this.deliveryCost = deliveryCost; }
    public double getTotalWeight() { return totalWeight; }
    public void setTotalWeight(double totalWeight) { this.totalWeight = totalWeight; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getDeliveredBy() { return deliveredBy; }
    public void setDeliveredBy(String deliveredBy) { this.deliveredBy = deliveredBy; }

    public double getTotalItemsCost() {
        return items.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }
}

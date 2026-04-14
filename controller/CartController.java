package com.inventory.controller;

import com.inventory.model.CartItem;
import com.inventory.service.CartService;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class CartController {

    private VBox root;
    private VBox itemList;
    private Label totalLabel;
    private Runnable onCheckout;

    public CartController(Runnable onClose) {
        buildUI();
    }

    public void setOnCheckout(Runnable r) { this.onCheckout = r; }

    private void buildUI() {
        root = new VBox(16);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("cart-root");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("🛒  Shopping Cart");
        title.getStyleClass().add("dialog-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label countLabel = new Label();
        countLabel.getStyleClass().add("cart-count-label");
        countLabel.textProperty().bind(
                Bindings.createStringBinding(() ->
                        CartService.getInstance().getItemCount() + " item(s)",
                        CartService.getInstance().itemCountProperty()));
        header.getChildren().addAll(title, spacer, countLabel);

        ScrollPane scroll = new ScrollPane();
        scroll.getStyleClass().add("cart-scroll");
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(340);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        itemList = new VBox(10);
        itemList.setPadding(new Insets(4));
        scroll.setContent(itemList);

        HBox footer = new HBox(16);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.getStyleClass().add("cart-footer");
        footer.setPadding(new Insets(14, 0, 0, 0));

        totalLabel = new Label("Total: $0.00");
        totalLabel.getStyleClass().add("cart-total");

        Button clearBtn = new Button("🗑 Clear Cart");
        clearBtn.getStyleClass().add("btn-sub-stock");
        clearBtn.setOnAction(e -> { CartService.getInstance().clear(); refreshItems(); });

        Button checkoutBtn = new Button("🚀 Proceed to Delivery");
        checkoutBtn.getStyleClass().add("btn-checkout");
        checkoutBtn.setOnAction(e -> { if (onCheckout != null) onCheckout.run(); });

        footer.getChildren().addAll(totalLabel, clearBtn, checkoutBtn);
        root.getChildren().addAll(header, new Separator(), scroll, footer);

        refreshItems();
    }

    public void refreshItems() {
        itemList.getChildren().clear();
        var items = CartService.getInstance().getItems();

        if (items.isEmpty()) {
            VBox empty = new VBox(10);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(40));
            Text icon = new Text("🛒");
            icon.setStyle("-fx-font-size: 40px;");
            Label msg = new Label("Your cart is empty");
            msg.getStyleClass().add("empty-label");
            empty.getChildren().addAll(icon, msg);
            itemList.getChildren().add(empty);
        } else {
            for (CartItem item : items) {
                itemList.getChildren().add(buildCartRow(item));
            }
        }
        updateTotal();
    }

    private HBox buildCartRow(CartItem item) {
        HBox row = new HBox(12);
        row.getStyleClass().add("cart-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));

        Label emoji = new Label(item.getProduct().getImageEmoji());
        emoji.getStyleClass().add("cart-row-emoji");

        VBox info = new VBox(3);
        Label nameL = new Label(item.getProduct().getName());
        nameL.getStyleClass().add("cart-row-name");
        Label compL = new Label(item.getProduct().getCompany() + " • $" + String.format("%.2f", item.getProduct().getPrice()) + " each");
        compL.getStyleClass().add("cart-row-comp");
        info.getChildren().addAll(nameL, compL);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Qty controls
        HBox qtyBox = new HBox(6);
        qtyBox.setAlignment(Pos.CENTER);
        Button minus = new Button("−");
        minus.getStyleClass().add("qty-btn");
        Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
        qtyLabel.getStyleClass().add("qty-label");
        qtyLabel.setPrefWidth(30);
        qtyLabel.setAlignment(Pos.CENTER);
        Button plus = new Button("+");
        plus.getStyleClass().add("qty-btn");

        minus.setOnAction(e -> {
            CartService.getInstance().updateQuantity(item, item.getQuantity() - 1);
            refreshItems();
        });
        plus.setOnAction(e -> {
            int maxQty = item.getProduct().getQuantity();
            if (item.getQuantity() < maxQty) {
                CartService.getInstance().updateQuantity(item, item.getQuantity() + 1);
                refreshItems();
            }
        });

        qtyBox.getChildren().addAll(minus, qtyLabel, plus);

        Label lineTotal = new Label("$" + String.format("%.2f", item.getTotalPrice()));
        lineTotal.getStyleClass().add("cart-row-total");
        lineTotal.setPrefWidth(80);
        lineTotal.setAlignment(Pos.CENTER_RIGHT);

        Button removeBtn = new Button("✕");
        removeBtn.getStyleClass().add("cart-remove-btn");
        removeBtn.setOnAction(e -> { CartService.getInstance().removeFromCart(item); refreshItems(); });

        row.getChildren().addAll(emoji, info, qtyBox, lineTotal, removeBtn);
        return row;
    }

    private void updateTotal() {
        double total = CartService.getInstance().getTotalCost();
        double weight = CartService.getInstance().getTotalWeight();
        totalLabel.setText(String.format("Total: $%.2f  |  %.2f kg", total, weight));
    }

    public VBox getView() { return root; }
}

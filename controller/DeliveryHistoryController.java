package com.inventory.controller;

import com.inventory.data.DataStore;
import com.inventory.model.CartItem;
import com.inventory.model.DeliveryRecord;
import com.inventory.service.AuthService;
import com.inventory.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.List;

public class DeliveryHistoryController {

    private BorderPane root;

    public DeliveryHistoryController() { buildUI(); }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");
        root.setLeft(buildSidebar());
        root.setCenter(buildHistoryContent());
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        VBox logoBox = new VBox(4);
        logoBox.getStyleClass().add("sidebar-logo-box");
        logoBox.setPadding(new Insets(24, 20, 20, 20));
        Text logoIcon = new Text("📦");
        logoIcon.getStyleClass().add("sidebar-logo-icon");
        Text logoText = new Text("NexStock");
        logoText.getStyleClass().add("sidebar-logo-text");
        logoBox.getChildren().addAll(logoIcon, logoText);

        VBox navItems = new VBox(2);
        navItems.setPadding(new Insets(10, 10, 0, 10));

        Button backBtn = new Button("◀  Back to Inventory");
        backBtn.getStyleClass().add("sidebar-nav-btn");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setOnAction(e -> SceneManager.getInstance().showMain());

        navItems.getChildren().add(backBtn);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox bottomBox = new VBox(8);
        bottomBox.getStyleClass().add("sidebar-bottom");
        bottomBox.setPadding(new Insets(12, 10, 16, 10));
        Label userLabel = new Label("👤  " + AuthService.getInstance().getCurrentUser().getUsername());
        userLabel.getStyleClass().add("sidebar-user-label");
        Button logoutBtn = new Button("⏏  Logout");
        logoutBtn.getStyleClass().add("btn-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> { AuthService.getInstance().logout(); SceneManager.getInstance().showLogin(); });
        bottomBox.getChildren().addAll(userLabel, logoutBtn);

        sidebar.getChildren().addAll(logoBox, navItems, spacer, bottomBox);
        return sidebar;
    }

    private ScrollPane buildHistoryContent() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(28));

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("📋  Delivery History");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        List<DeliveryRecord> records = DataStore.getInstance().getDeliveries();
        Label countLabel = new Label(records.size() + " delivery records");
        countLabel.getStyleClass().add("cart-count-label");
        header.getChildren().addAll(title, spacer, countLabel);

        container.getChildren().add(header);
        container.getChildren().add(new Separator());

        if (records.isEmpty()) {
            VBox empty = new VBox(10);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(60));
            Text icon = new Text("📦");
            icon.setStyle("-fx-font-size: 48px;");
            Label msg = new Label("No delivery records yet.");
            msg.getStyleClass().add("empty-label");
            empty.getChildren().addAll(icon, msg);
            container.getChildren().add(empty);
        } else {
            for (DeliveryRecord record : records) {
                container.getChildren().add(buildHistoryCard(record));
            }
        }

        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("main-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }

    private VBox buildHistoryCard(DeliveryRecord record) {
        VBox card = new VBox(12);
        card.getStyleClass().add("history-card");
        card.setPadding(new Insets(20, 24, 20, 24));

        // Header row
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label(record.getDeliveryId());
        idLabel.getStyleClass().add("history-id");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label timeLabel = new Label("🕐  " + record.getTimestamp());
        timeLabel.getStyleClass().add("history-time");

        Label byLabel = new Label("👤  " + record.getDeliveredBy());
        byLabel.getStyleClass().add("history-time");

        headerRow.getChildren().addAll(idLabel, spacer, byLabel, timeLabel);

        // Address row
        HBox addrRow = new HBox(8);
        addrRow.setAlignment(Pos.CENTER_LEFT);
        Label addrIcon = new Label("📍");
        Label addrLabel = new Label(record.getAddress() + ", " + record.getCity() + ", " + record.getCountry());
        addrLabel.getStyleClass().add("history-address");
        addrRow.getChildren().addAll(addrIcon, addrLabel);

        Separator sep = new Separator();

        // Products
        VBox productsBox = new VBox(6);
        Label prodTitle = new Label("Products:");
        prodTitle.getStyleClass().add("detail-key");
        productsBox.getChildren().add(prodTitle);

        for (CartItem item : record.getItems()) {
            HBox itemRow = new HBox(10);
            itemRow.setAlignment(Pos.CENTER_LEFT);
            Label emojiL = new Label(item.getProduct().getImageEmoji());
            emojiL.setStyle("-fx-font-size: 16px;");
            Label nameL = new Label(item.getProduct().getName());
            nameL.getStyleClass().add("cart-row-name");
            Label qtyL = new Label("× " + item.getQuantity());
            qtyL.getStyleClass().add("cart-row-comp");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label priceL = new Label("$" + String.format("%.2f", item.getTotalPrice()));
            priceL.getStyleClass().add("cart-row-total");
            itemRow.getChildren().addAll(emojiL, nameL, qtyL, sp, priceL);
            productsBox.getChildren().add(itemRow);
        }

        // Cost summary
        HBox costRow = new HBox(20);
        costRow.setAlignment(Pos.CENTER_RIGHT);
        costRow.getStyleClass().add("history-cost-row");
        costRow.setPadding(new Insets(8, 0, 0, 0));

        Label weightL = new Label(String.format("⚖️  %.2f kg", record.getTotalWeight()));
        weightL.getStyleClass().add("history-time");

        Label shippingL = new Label("🚚 Shipping: $" + String.format("%.2f", record.getDeliveryCost()));
        shippingL.getStyleClass().add("history-shipping");

        Label itemsCostL = new Label("Items: $" + String.format("%.2f", record.getTotalItemsCost()));
        itemsCostL.getStyleClass().add("history-time");

        double grand = record.getTotalItemsCost() + record.getDeliveryCost();
        Label grandL = new Label("Grand Total: $" + String.format("%.2f", grand));
        grandL.getStyleClass().add("history-grand");

        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        costRow.getChildren().addAll(sp2, weightL, itemsCostL, shippingL, grandL);

        card.getChildren().addAll(headerRow, addrRow, sep, productsBox, costRow);
        return card;
    }

    public BorderPane getView() { return root; }
}

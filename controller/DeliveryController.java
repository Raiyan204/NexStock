package com.inventory.controller;

import com.inventory.model.CartItem;
import com.inventory.model.DeliveryRecord;
import com.inventory.service.AuthService;
import com.inventory.service.CartService;
import com.inventory.service.DeliveryService;
import com.inventory.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class DeliveryController {

    private BorderPane root;
    private ComboBox<String> countryCombo;
    private TextField addressField;
    private TextField cityField;
    private Label shippingCostLabel;
    private Label breakdownLabel;
    private Label totalItemsLabel;
    private Label grandTotalLabel;
    private VBox orderSummary;

    private static final List<String> COUNTRIES = List.of(
        "Bangladesh", "Afghanistan", "Albania", "Algeria", "Argentina", "Australia",
        "Austria", "Belgium", "Brazil", "Canada", "Chile", "China", "Colombia",
        "Croatia", "Czech Republic", "Denmark", "Egypt", "Ethiopia", "Finland",
        "France", "Germany", "Ghana", "Greece", "Hungary", "India", "Indonesia",
        "Iran", "Iraq", "Ireland", "Israel", "Italy", "Japan", "Jordan", "Kenya",
        "Malaysia", "Mexico", "Morocco", "Netherlands", "New Zealand", "Nigeria",
        "Norway", "Pakistan", "Philippines", "Poland", "Portugal", "Romania",
        "Russia", "Saudi Arabia", "Singapore", "South Africa", "South Korea",
        "Spain", "Sri Lanka", "Sweden", "Switzerland", "Thailand", "Turkey",
        "Ukraine", "United Arab Emirates", "United Kingdom", "United States",
        "Vietnam", "Zimbabwe"
    );

    public DeliveryController() { buildUI(); }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");
        root.setLeft(buildSidebar());
        root.setCenter(buildDeliveryContent());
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

        Button histBtn = new Button("📋  Delivery History");
        histBtn.getStyleClass().add("sidebar-nav-btn");
        histBtn.setMaxWidth(Double.MAX_VALUE);
        histBtn.setOnAction(e -> SceneManager.getInstance().showDeliveryHistory());

        navItems.getChildren().addAll(backBtn, histBtn);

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

    private ScrollPane buildDeliveryContent() {
        HBox mainContent = new HBox(24);
        mainContent.setPadding(new Insets(28));
        mainContent.setAlignment(Pos.TOP_LEFT);

        // Left: Address form
        VBox formPanel = new VBox(18);
        formPanel.getStyleClass().add("delivery-form-panel");
        formPanel.setPadding(new Insets(28));
        formPanel.setPrefWidth(480);
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        Label formTitle = new Label("📍  Delivery Address");
        formTitle.getStyleClass().add("section-title");

        // Country
        VBox countryBox = new VBox(6);
        Label countryLabel = new Label("COUNTRY");
        countryLabel.getStyleClass().add("field-label");
        countryCombo = new ComboBox<>(FXCollections.observableArrayList(COUNTRIES));
        countryCombo.getStyleClass().add("delivery-combo");
        countryCombo.setMaxWidth(Double.MAX_VALUE);
        countryCombo.setPromptText("Select country...");
        countryCombo.setOnAction(e -> recalcShipping());

        // Make country combo searchable
        countryCombo.setEditable(true);
        countryCombo.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            List<String> filtered = COUNTRIES.stream()
                    .filter(c -> c.toLowerCase().startsWith(newVal.toLowerCase()))
                    .collect(java.util.stream.Collectors.toList());
            countryCombo.setItems(FXCollections.observableArrayList(filtered));
            if (!filtered.isEmpty() && !newVal.isBlank()) countryCombo.show();
        });

        countryBox.getChildren().addAll(countryLabel, countryCombo);

        // City
        VBox cityBox = new VBox(6);
        Label cityLabel = new Label("CITY");
        cityLabel.getStyleClass().add("field-label");
        cityField = new TextField();
        cityField.getStyleClass().add("login-field");
        cityField.setPromptText("Enter city");
        cityBox.getChildren().addAll(cityLabel, cityField);

        // Address
        VBox addrBox = new VBox(6);
        Label addrLabel = new Label("STREET ADDRESS");
        addrLabel.getStyleClass().add("field-label");
        addressField = new TextField();
        addressField.getStyleClass().add("login-field");
        addressField.setPromptText("Street address, building, floor...");
        addrBox.getChildren().addAll(addrLabel, addressField);

        // Delivery cost
        VBox costPanel = new VBox(10);
        costPanel.getStyleClass().add("cost-panel");
        costPanel.setPadding(new Insets(16));

        Label costTitle = new Label("Shipping Cost");
        costTitle.getStyleClass().add("detail-section-title");

        shippingCostLabel = new Label("—");
        shippingCostLabel.getStyleClass().add("shipping-cost-big");

        breakdownLabel = new Label("Select a country to calculate shipping");
        breakdownLabel.getStyleClass().add("shipping-breakdown");
        breakdownLabel.setWrapText(true);

        Label weightInfo = new Label(String.format("Total package weight: %.2f kg", CartService.getInstance().getTotalWeight()));
        weightInfo.getStyleClass().add("shipping-breakdown");

        costPanel.getChildren().addAll(costTitle, shippingCostLabel, breakdownLabel, weightInfo);

        Button deliverBtn = new Button("✅  Confirm & Deliver");
        deliverBtn.getStyleClass().add("btn-deliver");
        deliverBtn.setMaxWidth(Double.MAX_VALUE);
        deliverBtn.setOnAction(e -> handleDeliver());

        formPanel.getChildren().addAll(formTitle, new Separator(), countryBox, cityBox, addrBox, costPanel, deliverBtn);

        // Right: Order summary
        VBox summaryPanel = new VBox(14);
        summaryPanel.getStyleClass().add("delivery-form-panel");
        summaryPanel.setPadding(new Insets(28));
        summaryPanel.setPrefWidth(360);

        Label summaryTitle = new Label("🛒  Order Summary");
        summaryTitle.getStyleClass().add("section-title");

        orderSummary = new VBox(8);
        buildOrderSummary();

        Separator sep2 = new Separator();

        totalItemsLabel = new Label();
        totalItemsLabel.getStyleClass().add("summary-total");
        grandTotalLabel = new Label();
        grandTotalLabel.getStyleClass().add("summary-grand");
        updateSummaryTotals();

        summaryPanel.getChildren().addAll(summaryTitle, new Separator(), orderSummary, sep2, totalItemsLabel, grandTotalLabel);

        mainContent.getChildren().addAll(formPanel, summaryPanel);

        ScrollPane scroll = new ScrollPane(mainContent);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("main-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }

    private void buildOrderSummary() {
        orderSummary.getChildren().clear();
        for (CartItem item : CartService.getInstance().getItems()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label emoji = new Label(item.getProduct().getImageEmoji());
            emoji.setStyle("-fx-font-size:18px;");
            VBox info = new VBox(2);
            Label nameL = new Label(item.getProduct().getName());
            nameL.getStyleClass().add("cart-row-name");
            Label qtyL = new Label("x" + item.getQuantity() + "  (" + item.getProduct().getWeightKg() + "kg each)");
            qtyL.getStyleClass().add("cart-row-comp");
            info.getChildren().addAll(nameL, qtyL);
            HBox.setHgrow(info, Priority.ALWAYS);
            Label price = new Label("$" + String.format("%.2f", item.getTotalPrice()));
            price.getStyleClass().add("cart-row-total");
            row.getChildren().addAll(emoji, info, price);
            orderSummary.getChildren().add(row);
        }
    }

    private void updateSummaryTotals() {
        double itemsCost = CartService.getInstance().getTotalCost();
        totalItemsLabel.setText("Items total: $" + String.format("%.2f", itemsCost));
        grandTotalLabel.setText("Grand Total: $" + String.format("%.2f", itemsCost));
    }

    private void recalcShipping() {
        String country = getSelectedCountry();
        if (country == null || country.isBlank()) return;
        double weight = CartService.getInstance().getTotalWeight();
        double cost = DeliveryService.getInstance().calculateDeliveryCost(weight, country);
        String breakdown = DeliveryService.getInstance().getDeliveryBreakdown(weight, country);
        shippingCostLabel.setText("$" + String.format("%.2f", cost));
        breakdownLabel.setText(breakdown);
        double itemsCost = CartService.getInstance().getTotalCost();
        grandTotalLabel.setText(String.format("Grand Total: $%.2f", itemsCost + cost));
    }

    private String getSelectedCountry() {
        String val = countryCombo.getValue();
        if (val == null) val = countryCombo.getEditor().getText();
        return val == null ? "" : val.trim();
    }

    private void handleDeliver() {
        String country = getSelectedCountry();
        String city = cityField.getText().trim();
        String address = addressField.getText().trim();

        if (country.isBlank()) { showAlert("Missing Info", "Please select a country."); return; }
        if (city.isBlank()) { showAlert("Missing Info", "Please enter a city."); return; }
        if (address.isBlank()) { showAlert("Missing Info", "Please enter a street address."); return; }
        if (CartService.getInstance().getItems().isEmpty()) { showAlert("Empty Cart", "No items to deliver."); return; }

        List<CartItem> snapshot = new ArrayList<>(CartService.getInstance().getItems());
        String deliveredBy = AuthService.getInstance().getCurrentUser().getUsername();

        DeliveryRecord record = DeliveryService.getInstance()
                .processDelivery(address, city, country, snapshot, deliveredBy);

        showDeliveryConfirmation(record);
    }

    private void showDeliveryConfirmation(DeliveryRecord record) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Delivery Confirmed!");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("detail-dialog");
        dialog.getDialogPane().setPrefWidth(440);

        VBox content = new VBox(14);
        content.setPadding(new Insets(28));
        content.setAlignment(Pos.CENTER);

        Text checkIcon = new Text("✅");
        checkIcon.setStyle("-fx-font-size: 48px;");

        Label titleL = new Label("Delivery Dispatched!");
        titleL.getStyleClass().add("dialog-title");

        VBox details = new VBox(8);
        details.getStyleClass().add("detail-extras");
        details.setPadding(new Insets(14));
        addConfirmRow(details, "Delivery ID", record.getDeliveryId());
        addConfirmRow(details, "Address", record.getAddress() + ", " + record.getCity());
        addConfirmRow(details, "Country", record.getCountry());
        addConfirmRow(details, "Items", String.valueOf(record.getItems().size()) + " product(s)");
        addConfirmRow(details, "Total Weight", String.format("%.2f kg", record.getTotalWeight()));
        addConfirmRow(details, "Shipping Cost", String.format("$%.2f", record.getDeliveryCost()));
        addConfirmRow(details, "Items Cost", String.format("$%.2f", record.getTotalItemsCost()));
        addConfirmRow(details, "Grand Total", String.format("$%.2f", record.getTotalItemsCost() + record.getDeliveryCost()));

        content.getChildren().addAll(checkIcon, titleL, details);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
        SceneManager.getInstance().showMain();
    }

    private void addConfirmRow(VBox box, String key, String val) {
        HBox row = new HBox(10);
        Label k = new Label(key + ":");
        k.getStyleClass().add("detail-key");
        k.setPrefWidth(120);
        Label v = new Label(val);
        v.getStyleClass().add("detail-val");
        row.getChildren().addAll(k, v);
        box.getChildren().add(row);
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setTitle(title);
        a.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        a.showAndWait();
    }

    public BorderPane getView() { return root; }
}

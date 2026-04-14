package com.inventory.controller;

import com.inventory.data.DataStore;
import com.inventory.model.product.*;
import com.inventory.service.AuthService;
import com.inventory.service.CartService;
import com.inventory.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    private BorderPane root;
    private FlowPane productGrid;
    private TextField searchField;
    private ComboBox<String> searchByCombo;
    private ComboBox<String> categoryCombo;
    private Label cartCountLabel;
    private String activeCategory = "All";

    public MainController() { buildUI(); }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");

        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());
        root.setCenter(buildProductArea());
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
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

        Label catHeader = new Label("CATEGORIES");
        catHeader.getStyleClass().add("sidebar-section-header");
        catHeader.setPadding(new Insets(20, 20, 8, 20));

        VBox navItems = new VBox(2);
        navItems.setPadding(new Insets(0, 10, 0, 10));

        String[][] navData = {
            {"🗂️", "All Products", "All"},
            {"📱", "Phones", "Phones"},
            {"💻", "Laptops", "Laptops"},
            {"🔌", "Electronics", "Electronics"},
            {"🎮", "Gadgets", "Gadgets"},
            {"🏠", "Smart Devices", "Smart Devices"}
        };

        for (String[] nd : navData) {
            Button btn = new Button(nd[0] + "  " + nd[1]);
            btn.getStyleClass().add("sidebar-nav-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            String catKey = nd[2];
            btn.setOnAction(e -> {
                activeCategory = catKey;
                filterProducts();
            });
            navItems.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label toolsHeader = new Label("TOOLS");
        toolsHeader.getStyleClass().add("sidebar-section-header");
        toolsHeader.setPadding(new Insets(10, 20, 8, 20));

        VBox toolItems = new VBox(2);
        toolItems.setPadding(new Insets(0, 10, 0, 10));

        Button historyBtn = new Button("📋  Delivery History");
        historyBtn.getStyleClass().add("sidebar-nav-btn");
        historyBtn.setMaxWidth(Double.MAX_VALUE);
        historyBtn.setOnAction(e -> SceneManager.getInstance().showDeliveryHistory());

        Button cartBtn2 = new Button("🛒  View Cart");
        cartBtn2.getStyleClass().add("sidebar-nav-btn");
        cartBtn2.setMaxWidth(Double.MAX_VALUE);
        cartBtn2.setOnAction(e -> showCartDialog());

        toolItems.getChildren().addAll(historyBtn, cartBtn2);

        if (AuthService.getInstance().isAdmin()) {
            Label adminHeader = new Label("ADMIN");
            adminHeader.getStyleClass().add("sidebar-section-header");
            adminHeader.setPadding(new Insets(10, 20, 8, 20));

            Button addEmpBtn = new Button("👤  Add Employee");
            addEmpBtn.getStyleClass().add("sidebar-nav-btn");
            addEmpBtn.setMaxWidth(Double.MAX_VALUE);
            addEmpBtn.setOnAction(e -> showAddEmployeeDialog());

            VBox adminItems = new VBox(2);
            adminItems.setPadding(new Insets(0, 10, 0, 10));
            adminItems.getChildren().add(addEmpBtn);

            sidebar.getChildren().addAll(logoBox, catHeader, navItems, spacer, toolsHeader, toolItems, adminHeader, adminItems);
        } else {
            sidebar.getChildren().addAll(logoBox, catHeader, navItems, spacer, toolsHeader, toolItems);
        }

        // Logout at bottom
        VBox bottomBox = new VBox();
        bottomBox.getStyleClass().add("sidebar-bottom");
        bottomBox.setPadding(new Insets(12, 10, 16, 10));
        Label userLabel = new Label("👤  " + AuthService.getInstance().getCurrentUser().getUsername()
                + (AuthService.getInstance().isAdmin() ? " (Admin)" : ""));
        userLabel.getStyleClass().add("sidebar-user-label");
        Button logoutBtn = new Button("⏏  Logout");
        logoutBtn.getStyleClass().add("btn-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> { AuthService.getInstance().logout(); SceneManager.getInstance().showLogin(); });
        bottomBox.getChildren().addAll(userLabel, logoutBtn);
        sidebar.getChildren().add(bottomBox);

        return sidebar;
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox topBar = new HBox(12);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 20, 14, 24));

        Text title = new Text("Product Inventory");
        title.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Search
        searchField = new TextField();
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Search products...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> filterProducts());

        searchByCombo = new ComboBox<>(FXCollections.observableArrayList("Name", "Company", "Product Tag"));
        searchByCombo.getStyleClass().add("combo-search-by");
        searchByCombo.setValue("Name");
        searchByCombo.setOnAction(e -> filterProducts());

        // Cart button
        StackPane cartPane = new StackPane();
        Button cartBtn = new Button("🛒");
        cartBtn.getStyleClass().add("cart-btn");
        cartBtn.setOnAction(e -> showCartDialog());

        cartCountLabel = new Label("0");
        cartCountLabel.getStyleClass().add("cart-badge");
        StackPane.setAlignment(cartCountLabel, Pos.TOP_RIGHT);

        CartService.getInstance().itemCountProperty().addListener((obs, o, n) -> {
            cartCountLabel.setText(String.valueOf(n.intValue()));
            cartCountLabel.setVisible(n.intValue() > 0);
        });
        cartCountLabel.setVisible(CartService.getInstance().getItemCount() > 0);
        cartCountLabel.setText(String.valueOf(CartService.getInstance().getItemCount()));

        cartPane.getChildren().addAll(cartBtn, cartCountLabel);

        topBar.getChildren().addAll(title, spacer, searchByCombo, searchField, cartPane);
        return topBar;
    }

    // ── Product Area ──────────────────────────────────────────────────────────
    private ScrollPane buildProductArea() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24, 24, 24, 24));

        // Category filter chips
        HBox chips = new HBox(10);
        chips.setAlignment(Pos.CENTER_LEFT);
        String[] cats = {"All", "Phones", "Laptops", "Electronics", "Gadgets", "Smart Devices"};
        for (String cat : cats) {
            Button chip = new Button(cat);
            chip.getStyleClass().add("category-chip");
            chip.setOnAction(e -> { activeCategory = cat; filterProducts(); });
            chips.getChildren().add(chip);
        }

        productGrid = new FlowPane();
        productGrid.getStyleClass().add("product-grid");
        productGrid.setHgap(18);
        productGrid.setVgap(18);

        container.getChildren().addAll(chips, productGrid);

        ScrollPane scroll = new ScrollPane(container);
        scroll.getStyleClass().add("main-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        loadProducts();
        return scroll;
    }

    private void loadProducts() {
        filterProducts();
    }

    private void filterProducts() {
        String query = searchField != null ? searchField.getText().toLowerCase() : "";
        String searchBy = searchByCombo != null ? searchByCombo.getValue() : "Name";

        List<Product> all = DataStore.getInstance().getProducts();
        List<Product> filtered = all.stream().filter(p -> {
            boolean catMatch = "All".equals(activeCategory) || activeCategory.equals(p.getCategoryLabel());
            if (!catMatch) return false;
            if (query.isBlank()) return true;
            return switch (searchBy) {
                case "Company" -> p.getCompany().toLowerCase().contains(query);
                case "Product Tag" -> p.getProductTag().toLowerCase().contains(query);
                default -> p.getName().toLowerCase().contains(query);
            };
        }).collect(Collectors.toList());

        productGrid.getChildren().clear();
        for (Product p : filtered) {
            productGrid.getChildren().add(buildProductCard(p));
        }
    }

    // ── Product Card ──────────────────────────────────────────────────────────
    private VBox buildProductCard(Product p) {
        VBox card = new VBox(10);
        card.getStyleClass().add("product-card");
        card.setPrefWidth(210);
        card.setMaxWidth(210);
        card.setPadding(new Insets(16));

        // Category badge
        Label catBadge = new Label(p.getCategoryLabel());
        catBadge.getStyleClass().add("cat-badge");
        catBadge.setStyle("-fx-background-color: " + p.getCategoryColor() + "22; -fx-text-fill: " + p.getCategoryColor() + ";");

        // Emoji image
        StackPane imgBox = new StackPane();
        imgBox.getStyleClass().add("card-img-box");
        imgBox.setPrefSize(160, 120);
        Text emoji = new Text(p.getImageEmoji());
        emoji.getStyleClass().add("card-emoji");
        imgBox.getChildren().add(emoji);

        Label name = new Label(p.getName());
        name.getStyleClass().add("card-name");
        name.setWrapText(true);

        Label company = new Label(p.getCompany());
        company.getStyleClass().add("card-company");

        Label price = new Label(String.format("$%.2f", p.getPrice()));
        price.getStyleClass().add("card-price");

        HBox stockBox = new HBox(6);
        stockBox.setAlignment(Pos.CENTER_LEFT);
        Label stockLabel = new Label("Stock: ");
        stockLabel.getStyleClass().add("card-stock-label");
        Label stockVal = new Label(String.valueOf(p.getQuantity()));
        stockVal.getStyleClass().add(p.getQuantity() > 5 ? "card-stock-ok" : "card-stock-low");
        stockBox.getChildren().addAll(stockLabel, stockVal);

        card.getChildren().addAll(catBadge, imgBox, name, company, price, stockBox);

        // Click to open detail
        card.setOnMouseClicked(e -> showProductDetail(p));
        card.setOnMouseEntered(e -> card.getStyleClass().add("product-card-hover"));
        card.setOnMouseExited(e -> card.getStyleClass().remove("product-card-hover"));

        return card;
    }

    // ── Product Detail Dialog ─────────────────────────────────────────────────
    private void showProductDetail(Product p) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(p.getName());
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("detail-dialog");
        dialog.getDialogPane().setPrefWidth(500);

        VBox content = new VBox(16);
        content.setPadding(new Insets(24));

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane imgBox = new StackPane();
        imgBox.getStyleClass().add("detail-img-box");
        imgBox.setPrefSize(100, 100);
        Text emoji = new Text(p.getImageEmoji());
        emoji.getStyleClass().add("detail-emoji");
        imgBox.getChildren().add(emoji);

        VBox info = new VBox(6);
        Label nameL = new Label(p.getName());
        nameL.getStyleClass().add("detail-name");
        Label compL = new Label(p.getCompany() + " • " + p.getCategoryLabel());
        compL.getStyleClass().add("detail-company");
        Label tagL = new Label("#" + p.getProductTag());
        tagL.getStyleClass().add("detail-tag");
        Label priceL = new Label(String.format("$%.2f", p.getPrice()));
        priceL.getStyleClass().add("detail-price");
        info.getChildren().addAll(nameL, compL, tagL, priceL);
        header.getChildren().addAll(imgBox, info);

        Label descL = new Label(p.getDescription());
        descL.getStyleClass().add("detail-desc");
        descL.setWrapText(true);

        // Extra info
        VBox extras = new VBox(4);
        extras.getStyleClass().add("detail-extras");
        extras.setPadding(new Insets(12));
        addDetailRow(extras, "Weight", p.getWeightKg() + " kg");
        if (p instanceof Phone ph) {
            addDetailRow(extras, "OS", ph.getOs());
            addDetailRow(extras, "Storage", ph.getStorageGB() + " GB");
        } else if (p instanceof Laptop l) {
            addDetailRow(extras, "Processor", l.getProcessor());
            addDetailRow(extras, "RAM", l.getRamGB() + " GB");
            addDetailRow(extras, "Storage", l.getStorageGB() + " GB");
        } else if (p instanceof Electronics e) {
            addDetailRow(extras, "Warranty", e.getWarrantyMonths() + " months");
        } else if (p instanceof Gadget g) {
            addDetailRow(extras, "Connectivity", g.getConnectivity());
        } else if (p instanceof SmartDevice s) {
            addDetailRow(extras, "Voice Assistant", s.getVoiceAssistant());
        }

        // Inventory controls
        VBox invBox = new VBox(8);
        invBox.getStyleClass().add("detail-inv-box");
        invBox.setPadding(new Insets(14));
        Label invTitle = new Label("Inventory Management");
        invTitle.getStyleClass().add("detail-section-title");

        HBox invControls = new HBox(10);
        invControls.setAlignment(Pos.CENTER_LEFT);
        Label currentStock = new Label("Current: " + p.getQuantity());
        currentStock.getStyleClass().add("detail-stock");

        Spinner<Integer> invSpinner = new Spinner<>(1, 999, 1);
        invSpinner.getStyleClass().add("inv-spinner");
        invSpinner.setPrefWidth(100);

        Button addInvBtn = new Button("+ Add Stock");
        addInvBtn.getStyleClass().add("btn-add-stock");
        Button subInvBtn = new Button("- Remove Stock");
        subInvBtn.getStyleClass().add("btn-sub-stock");

        addInvBtn.setOnAction(e -> {
            DataStore.getInstance().updateProductQuantity(p.getId(), invSpinner.getValue());
            currentStock.setText("Current: " + p.getQuantity());
            filterProducts();
        });
        subInvBtn.setOnAction(e -> {
            DataStore.getInstance().updateProductQuantity(p.getId(), -invSpinner.getValue());
            currentStock.setText("Current: " + p.getQuantity());
            filterProducts();
        });

        invControls.getChildren().addAll(currentStock, invSpinner, addInvBtn, subInvBtn);
        invBox.getChildren().addAll(invTitle, invControls);

        // Delivery controls
        VBox delivBox = new VBox(8);
        delivBox.getStyleClass().add("detail-deliv-box");
        delivBox.setPadding(new Insets(14));
        Label delivTitle = new Label("Delivery Options");
        delivTitle.getStyleClass().add("detail-section-title");

        HBox delivControls = new HBox(10);
        delivControls.setAlignment(Pos.CENTER_LEFT);
        Label qtyLabel = new Label("Quantity:");
        qtyLabel.getStyleClass().add("detail-stock");
        Spinner<Integer> qtySpinner = new Spinner<>(1, Math.max(1, p.getQuantity()), 1);
        qtySpinner.getStyleClass().add("inv-spinner");
        qtySpinner.setPrefWidth(90);

        Button addCartBtn = new Button("🛒 Add to Cart");
        addCartBtn.getStyleClass().add("btn-add-cart");

        Button sendNowBtn = new Button("🚀 Send Now");
        sendNowBtn.getStyleClass().add("btn-send-now");

        addCartBtn.setOnAction(e -> {
            if (p.getQuantity() < qtySpinner.getValue()) {
                showAlert("Insufficient Stock", "Only " + p.getQuantity() + " units available.");
                return;
            }
            CartService.getInstance().addToCart(p, qtySpinner.getValue());
            showInfo("Added to Cart", qtySpinner.getValue() + "x " + p.getName() + " added to cart.");
        });

        sendNowBtn.setOnAction(e -> {
            if (p.getQuantity() < qtySpinner.getValue()) {
                showAlert("Insufficient Stock", "Only " + p.getQuantity() + " units available.");
                return;
            }
            CartService.getInstance().clear();
            CartService.getInstance().addToCart(p, qtySpinner.getValue());
            dialog.close();
            SceneManager.getInstance().showDelivery();
        });

        delivControls.getChildren().addAll(qtyLabel, qtySpinner, addCartBtn, sendNowBtn);
        delivBox.getChildren().addAll(delivTitle, delivControls);

        content.getChildren().addAll(header, new Separator(), descL, extras, invBox, delivBox);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void addDetailRow(VBox box, String key, String val) {
        HBox row = new HBox(10);
        Label k = new Label(key + ":");
        k.getStyleClass().add("detail-key");
        k.setPrefWidth(100);
        Label v = new Label(val);
        v.getStyleClass().add("detail-val");
        row.getChildren().addAll(k, v);
        box.getChildren().add(row);
    }

    // ── Cart Dialog ───────────────────────────────────────────────────────────
    private void showCartDialog() {
        CartController cartController = new CartController(() -> {});
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Shopping Cart");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("detail-dialog");
        dialog.getDialogPane().setPrefWidth(680);
        dialog.getDialogPane().setPrefHeight(560);
        dialog.getDialogPane().setContent(cartController.getView());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        cartController.setOnCheckout(() -> {
            dialog.close();
            SceneManager.getInstance().showDelivery();
        });

        dialog.showAndWait();
    }

    // ── Add Employee Dialog ───────────────────────────────────────────────────
    private void showAddEmployeeDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Employee");
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("detail-dialog");
        dialog.getDialogPane().setPrefWidth(420);

        VBox content = new VBox(16);
        content.setPadding(new Insets(24));

        Label title = new Label("Add New Employee");
        title.getStyleClass().add("dialog-title");

        Label adminPassLabel = new Label("Admin Password (verification)");
        adminPassLabel.getStyleClass().add("field-label");
        PasswordField adminPassField = new PasswordField();
        adminPassField.getStyleClass().add("login-field");
        adminPassField.setPromptText("Enter admin password");

        Label empUserLabel = new Label("New Employee Username");
        empUserLabel.getStyleClass().add("field-label");
        TextField empUserField = new TextField();
        empUserField.getStyleClass().add("login-field");
        empUserField.setPromptText("Username");

        Label empPassLabel = new Label("New Employee Password");
        empPassLabel.getStyleClass().add("field-label");
        PasswordField empPassField = new PasswordField();
        empPassField.getStyleClass().add("login-field");
        empPassField.setPromptText("Password");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("login-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button addBtn = new Button("Add Employee");
        addBtn.getStyleClass().add("btn-primary-login");
        addBtn.setMaxWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> {
            String adminPass = adminPassField.getText();
            String newUser = empUserField.getText().trim();
            String newPass = empPassField.getText();

            if (!AuthService.getInstance().verifyAdminPassword(adminPass)) {
                errorLabel.setText("Incorrect admin password.");
                errorLabel.setVisible(true); errorLabel.setManaged(true);
                return;
            }
            if (newUser.isBlank() || newPass.isBlank()) {
                errorLabel.setText("Username and password cannot be empty.");
                errorLabel.setVisible(true); errorLabel.setManaged(true);
                return;
            }
            if (DataStore.getInstance().addEmployee(newUser, newPass)) {
                showInfo("Employee Added", "Employee '" + newUser + "' has been added successfully.");
                dialog.close();
            } else {
                errorLabel.setText("Username already exists.");
                errorLabel.setVisible(true); errorLabel.setManaged(true);
            }
        });

        content.getChildren().addAll(title, adminPassLabel, adminPassField,
                empUserLabel, empUserField, empPassLabel, empPassField, errorLabel, addBtn);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
        dialog.showAndWait();
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setTitle(title);
        a.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle(title);
        a.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/inventory/css/style.css").toExternalForm());
        a.showAndWait();
    }

    public BorderPane getView() { return root; }
}

package com.inventory.controller;

import com.inventory.service.AuthService;
import com.inventory.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class LoginController {

    private VBox root;

    public LoginController() {
        buildUI();
    }

    private void buildUI() {
        root = new VBox();
        root.getStyleClass().add("login-root");
        root.setAlignment(Pos.CENTER);

        // Left panel - branding
        VBox leftPanel = new VBox(20);
        leftPanel.getStyleClass().add("login-left");
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(480);

        Text logo = new Text("📦");
        logo.getStyleClass().add("login-logo-icon");

        Text brand = new Text("NexStock");
        brand.getStyleClass().add("login-brand");

        Text tagline = new Text("Inventory & Delivery Management");
        tagline.getStyleClass().add("login-tagline");

        VBox features = new VBox(12);
        features.setAlignment(Pos.CENTER_LEFT);
        features.setPadding(new Insets(30, 60, 0, 60));
        String[] feats = {"⚡  Real-time Inventory Tracking", "🚀  Smart Delivery Dispatch", "📊  Complete Delivery History", "🔐  Role-Based Access Control"};
        for (String f : feats) {
            Label lbl = new Label(f);
            lbl.getStyleClass().add("login-feature");
            features.getChildren().add(lbl);
        }

        leftPanel.getChildren().addAll(logo, brand, tagline, features);

        // Right panel - form
        VBox rightPanel = new VBox(0);
        rightPanel.getStyleClass().add("login-right");
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPrefWidth(480);

        VBox formBox = new VBox(20);
        formBox.getStyleClass().add("login-form-box");
        formBox.setMaxWidth(380);
        formBox.setPadding(new Insets(48, 44, 48, 44));

        Text welcomeText = new Text("Welcome Back");
        welcomeText.getStyleClass().add("login-welcome");

        Text subText = new Text("Sign in to your account");
        subText.getStyleClass().add("login-subtext");

        VBox userBox = new VBox(6);
        Label userLabel = new Label("USERNAME");
        userLabel.getStyleClass().add("field-label");
        TextField usernameField = new TextField();
        usernameField.getStyleClass().add("login-field");
        usernameField.setPromptText("Enter username");
        userBox.getChildren().addAll(userLabel, usernameField);

        VBox passBox = new VBox(6);
        Label passLabel = new Label("PASSWORD");
        passLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("login-field");
        passwordField.setPromptText("Enter password");
        passBox.getChildren().addAll(passLabel, passwordField);

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("login-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button loginBtn = new Button("SIGN IN");
        loginBtn.getStyleClass().add("btn-primary-login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Label hint = new Label("Default admin: admin / admin123");
        hint.getStyleClass().add("login-hint");

        formBox.getChildren().addAll(welcomeText, subText, new Separator(), userBox, passBox, errorLabel, loginBtn, hint);
        rightPanel.getChildren().add(formBox);

        // Actions
        loginBtn.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));
        passwordField.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));

        HBox mainBox = new HBox();
        mainBox.setAlignment(Pos.CENTER);
        mainBox.getChildren().addAll(leftPanel, rightPanel);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        root.getChildren().add(mainBox);
        VBox.setVgrow(mainBox, Priority.ALWAYS);
        root.setPrefSize(1200, 750);
    }

    private void handleLogin(String username, String password, Label errorLabel) {
        if (username.isBlank() || password.isBlank()) {
            showError(errorLabel, "Please enter username and password.");
            return;
        }
        if (AuthService.getInstance().login(username, password)) {
            SceneManager.getInstance().showMain();
        } else {
            showError(errorLabel, "Invalid username or password.");
        }
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    public VBox getView() { return root; }
}

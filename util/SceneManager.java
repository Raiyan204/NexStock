package com.inventory.util;

import com.inventory.controller.*;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private static SceneManager instance;
    private Stage primaryStage;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) instance = new SceneManager();
        return instance;
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public Stage getPrimaryStage() { return primaryStage; }

    public void showLogin() {
        LoginController c = new LoginController();
        Scene scene = new Scene(c.getView(), 1200, 750);
        applyStyle(scene);
        primaryStage.setScene(scene);
    }

    public void showMain() {
        MainController c = new MainController();
        Scene scene = new Scene(c.getView(), 1280, 800);
        applyStyle(scene);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
    }

    public void showDelivery() {
        DeliveryController c = new DeliveryController();
        Scene scene = new Scene(c.getView(), 1280, 800);
        applyStyle(scene);
        primaryStage.setScene(scene);
    }

    public void showDeliveryHistory() {
        DeliveryHistoryController c = new DeliveryHistoryController();
        Scene scene = new Scene(c.getView(), 1280, 800);
        applyStyle(scene);
        primaryStage.setScene(scene);
    }

    private void applyStyle(Scene scene) {
        scene.getStylesheets().add(
            getClass().getResource("/com/inventory/css/style.css").toExternalForm());
    }
}

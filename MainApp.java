package com.inventory;

import com.inventory.data.DataStore;
import com.inventory.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DataStore.getInstance().initialize();
        SceneManager.getInstance().setPrimaryStage(primaryStage);
        primaryStage.setTitle("NexStock — Inventory & Delivery");
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        SceneManager.getInstance().showLogin();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

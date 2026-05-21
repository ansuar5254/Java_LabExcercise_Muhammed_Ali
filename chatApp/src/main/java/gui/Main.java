package gui;

import client.ClientConnection;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {
    private Stage primaryStage;
    private String stylesheetUrl;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("ChatApp - Real-Time Chat");
        
        // Window sizing
        this.primaryStage.setMinWidth(450);
        this.primaryStage.setMinHeight(550);

        // Load stylesheet
        URL cssResource = getClass().getResource("style.css");
        if (cssResource != null) {
            stylesheetUrl = cssResource.toExternalForm();
        } else {
            // Try fallback path if executed directly in target/classes or src/main/java
            stylesheetUrl = "file:src/main/java/gui/style.css";
            System.out.println("style.css resource loading fallback: " + stylesheetUrl);
        }

        showLoginScreen();
    }

    public void showLoginScreen() {
        LoginScreen loginScreen = new LoginScreen(primaryStage, this);
        Scene scene = new Scene(loginScreen, 450, 550);
        applyStyle(scene);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public void showChatScreen(ClientConnection connection) {
        ChatScreen chatScreen = new ChatScreen(primaryStage, this, connection);
        Scene scene = new Scene(chatScreen, 850, 600);
        applyStyle(scene);
        
        // Handle window close event to clean up socket connection
        primaryStage.setOnCloseRequest(event -> {
            connection.sendMessage("exit");
            connection.disconnect();
        });

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    private void applyStyle(Scene scene) {
        if (stylesheetUrl != null) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(stylesheetUrl);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

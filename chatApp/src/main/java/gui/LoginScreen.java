package gui;

import client.ClientConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginScreen extends VBox {
    private final Stage stage;
    private final Main app;
    private final ClientConnection connection;

    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    public LoginScreen(Stage stage, Main app) {
        this.stage = stage;
        this.app = app;
        this.connection = new ClientConnection();

        setupUI();
    }

    private void setupUI() {
        setSpacing(15);
        setPadding(new Insets(40));
        setAlignment(Pos.CENTER);
        setPrefSize(400, 500);
        setStyle("-fx-background-color: #0f0f12;");

        // Title and Subtitle
        Label titleLabel = new Label("ChatApp");
        titleLabel.getStyleClass().add("label-title");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-text-fill: linear-gradient(to right, #6366f1, #8b5cf6);");

        Label subtitleLabel = new Label("Secure Real-Time Messaging");
        subtitleLabel.getStyleClass().add("label-subtitle");

        // Input Fields container
        VBox inputContainer = new VBox(10);
        inputContainer.setAlignment(Pos.CENTER_LEFT);
        inputContainer.setMaxWidth(300);

        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #a1a1aa;");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");

        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #a1a1aa;");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        inputContainer.getChildren().addAll(usernameLabel, usernameField, passwordLabel, passwordField);

        // Error message label
        errorLabel = new Label();
        errorLabel.getStyleClass().add("label-error");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(300);

        // Buttons
        HBox buttonContainer = new HBox(12);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(140);
        loginButton.setOnAction(e -> handleAuth(true));

        Button registerButton = new Button("Register");
        registerButton.getStyleClass().add("button-secondary");
        registerButton.setPrefWidth(140);
        registerButton.setOnAction(e -> handleAuth(false));

        buttonContainer.getChildren().addAll(loginButton, registerButton);

        getChildren().addAll(titleLabel, subtitleLabel, inputContainer, errorLabel, buttonContainer);
    }

    private void handleAuth(boolean isLogin) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password cannot be empty.");
            return;
        }

        errorLabel.setText("Connecting to server...");

        // Network tasks in background or simple execution
        new Thread(() -> {
            try {
                // Connect to server (port 5000)
                connection.connect("localhost", 5000);

                String error;
                if (isLogin) {
                    error = connection.login(username, password);
                } else {
                    error = connection.register(username, password);
                }

                if (error == null) {
                    // Success
                    javafx.application.Platform.runLater(() -> app.showChatScreen(connection));
                } else {
                    final String errMsg = error;
                    javafx.application.Platform.runLater(() -> {
                        errorLabel.setText(errMsg);
                        connection.disconnect();
                    });
                }
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    errorLabel.setText("Could not connect to server: " + e.getMessage());
                    connection.disconnect();
                });
            }
        }).start();
    }
}

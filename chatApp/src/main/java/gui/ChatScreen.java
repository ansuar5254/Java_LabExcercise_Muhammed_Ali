package gui;

import client.ClientConnection;
import client.ClientListener;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatScreen extends BorderPane implements ClientListener {
    private final Stage stage;
    private final Main app;
    private final ClientConnection connection;

    private UserPanel userPanel;
    private TabPane tabPane;
    private Tab publicTab;
    private VBox publicMessageContainer;
    private TextField inputField;

    // Track active private tabs: lowercase username -> Tab
    private final Map<String, Tab> privateTabs = new ConcurrentHashMap<>();

    public ChatScreen(Stage stage, Main app, ClientConnection connection) {
        this.stage = stage;
        this.app = app;
        this.connection = connection;

        setupUI();
        connection.startListening(this);
    }

    private void setupUI() {
        setStyle("-fx-background-color: #0f0f12;");

        // 1. Sidebar (Online Users Panel)
        userPanel = new UserPanel();
        userPanel.setOnUserDoubleClicked(username -> {
            if (username.equalsIgnoreCase(connection.getCurrentUsername())) {
                return;
            }
            getOrCreatePrivateTab(username);
        });
        setLeft(userPanel);

        // 2. Center Chat Area (Tabs for different conversations)
        VBox centerArea = new VBox();
        centerArea.setSpacing(0);

        // Header Bar
        HBox header = new HBox();
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(10);
        
        Label loungeTitle = new Label("ChatApp Lounge");
        loungeTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        
        Label userStatusLabel = new Label("(Logged in as: " + connection.getCurrentUsername() + ")");
        userStatusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #8b5cf6;");
        
        HBox rightHeader = new HBox();
        HBox.setHgrow(rightHeader, Priority.ALWAYS);
        rightHeader.setAlignment(Pos.CENTER_RIGHT);
        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("button-secondary");
        logoutBtn.setOnAction(e -> handleLogout());
        rightHeader.getChildren().add(logoutBtn);

        header.getChildren().addAll(loungeTitle, userStatusLabel, rightHeader);

        // TabPane Setup
        tabPane = new TabPane();
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        // Public Lounge Tab
        publicTab = new Tab("Public Lounge");
        publicTab.setClosable(false);
        
        publicMessageContainer = new VBox(8);
        publicMessageContainer.setPadding(new Insets(15));
        publicMessageContainer.setStyle("-fx-background-color: #0f0f12;");
        
        ScrollPane publicScrollPane = new ScrollPane(publicMessageContainer);
        publicScrollPane.getStyleClass().add("scroll-pane");
        publicScrollPane.setFitToWidth(true);
        publicMessageContainer.heightProperty().addListener((observable, oldValue, newValue) -> {
            publicScrollPane.setVvalue(1.0);
        });
        
        publicTab.setContent(publicScrollPane);
        tabPane.getTabs().add(publicTab);

        // Input Bar
        HBox inputBar = new HBox(12);
        inputBar.getStyleClass().add("input-bar");
        inputBar.setAlignment(Pos.CENTER);

        inputField = new TextField();
        inputField.setPromptText("Type your message here...");
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputField.setOnAction(e -> sendMessage());

        Button sendBtn = new Button("Send");
        sendBtn.setPrefWidth(90);
        sendBtn.setOnAction(e -> sendMessage());

        inputBar.getChildren().addAll(inputField, sendBtn);

        centerArea.getChildren().addAll(header, tabPane, inputBar);
        setCenter(centerArea);
    }

    private synchronized VBox getOrCreatePrivateTab(String username) {
        String key = username.toLowerCase();
        Tab existingTab = privateTabs.get(key);
        if (existingTab != null) {
            Platform.runLater(() -> tabPane.getSelectionModel().select(existingTab));
            return (VBox) ((ScrollPane) existingTab.getContent()).getContent();
        }

        Tab tab = new Tab(username);
        tab.setClosable(true);
        tab.setOnClosed(e -> privateTabs.remove(key));

        VBox tabMessageContainer = new VBox(8);
        tabMessageContainer.setPadding(new Insets(15));
        tabMessageContainer.setStyle("-fx-background-color: #0f0f12;");

        ScrollPane tabScrollPane = new ScrollPane(tabMessageContainer);
        tabScrollPane.getStyleClass().add("scroll-pane");
        tabScrollPane.setFitToWidth(true);
        tabMessageContainer.heightProperty().addListener((observable, oldValue, newValue) -> {
            tabScrollPane.setVvalue(1.0);
        });

        tab.setContent(tabScrollPane);

        Platform.runLater(() -> {
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);
        });

        privateTabs.put(key, tab);

        // Request private history for this user
        connection.requestPrivateHistory(username);

        return tabMessageContainer;
    }

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;

        Tab activeTab = tabPane.getSelectionModel().getSelectedItem();
        if (activeTab == publicTab) {
            connection.sendMessage(msg);
        } else {
            String recipient = activeTab.getText();
            connection.sendPrivateMessage(recipient, msg);
        }
        inputField.clear();
        inputField.requestFocus();
    }

    private void handleLogout() {
        connection.sendMessage("exit");
        connection.disconnect();
        app.showLoginScreen();
    }

    // Network callbacks

    @Override
    public void onMessageReceived(String sender, String message) {
        boolean isMe = sender.equalsIgnoreCase(connection.getCurrentUsername());
        Platform.runLater(() -> {
            MessageBubble bubble = new MessageBubble(sender, message, isMe);
            publicMessageContainer.getChildren().add(bubble);
        });
    }

    @Override
    public void onUserListUpdated(List<String> usernames) {
        userPanel.updateUsers(usernames);
    }

    @Override
    public void onConnectionLost(String reason) {
        Platform.runLater(() -> {
            System.err.println("Connection lost: " + reason);
            app.showLoginScreen();
        });
    }

    @Override
    public void onPrivateMessageReceived(String sender, String message) {
        Platform.runLater(() -> {
            VBox container = getOrCreatePrivateTab(sender);
            MessageBubble bubble = new MessageBubble(sender, message, false);
            container.getChildren().add(bubble);
        });
    }

    @Override
    public void onPrivateMessageConfirmed(String recipient, String message) {
        Platform.runLater(() -> {
            VBox container = getOrCreatePrivateTab(recipient);
            MessageBubble bubble = new MessageBubble(connection.getCurrentUsername(), message, true);
            container.getChildren().add(bubble);
        });
    }

    @Override
    public void onPrivateMessageError(String recipient, String errorMessage) {
        Platform.runLater(() -> {
            VBox container = getOrCreatePrivateTab(recipient);
            MessageBubble bubble = new MessageBubble("System", errorMessage, false);
            container.getChildren().add(bubble);
        });
    }
}

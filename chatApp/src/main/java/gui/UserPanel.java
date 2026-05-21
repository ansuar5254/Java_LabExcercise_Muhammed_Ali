package gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.function.Consumer;

public class UserPanel extends VBox {
    private final Label titleLabel;
    private final ListView<String> userListView;
    private final ObservableList<String> userList = FXCollections.observableArrayList();

    public UserPanel() {
        setSpacing(10);
        getStyleClass().add("sidebar");
        setPrefWidth(220);

        titleLabel = new Label("Online Users (0)");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff; -fx-padding: 0 0 5px 0;");

        userListView = new ListView<>(userList);
        userListView.getStyleClass().add("list-view");
        
        // Use custom cell factory to display user avatars next to names
        userListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(String username, boolean empty) {
                super.updateItem(username, empty);
                if (empty || username == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cellLayout = new HBox(10);
                    cellLayout.setAlignment(Pos.CENTER_LEFT);
                    
                    StackPane avatar = AvatarGenerator.createAvatar(username, 12); // diameter = 24px
                    Label nameLabel = new Label(username);
                    nameLabel.setStyle("-fx-text-fill: inherit; -fx-font-weight: 500;");
                    
                    cellLayout.getChildren().addAll(avatar, nameLabel);
                    setGraphic(cellLayout);
                    setText(null);
                }
            }
        });
        
        VBox.setVgrow(userListView, Priority.ALWAYS);

        getChildren().addAll(titleLabel, userListView);
    }

    public void setOnUserDoubleClicked(Consumer<String> callback) {
        userListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedUser = userListView.getSelectionModel().getSelectedItem();
                if (selectedUser != null) {
                    callback.accept(selectedUser);
                }
            }
        });
    }

    public void updateUsers(List<String> usernames) {
        Platform.runLater(() -> {
            userList.setAll(usernames);
            titleLabel.setText("Online Users (" + usernames.size() + ")");
        });
    }
}

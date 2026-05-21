package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MessageBubble extends HBox {
    public MessageBubble(String sender, String message, boolean isMe) {
        setSpacing(8);
        
        if (isMe) {
            getStyleClass().add("message-bubble-container-me");
            setAlignment(Pos.TOP_RIGHT);
        } else {
            getStyleClass().add("message-bubble-container-other");
            setAlignment(Pos.TOP_LEFT);
        }
        
        VBox bubbleWrapper = new VBox(2);
        if (isMe) {
            bubbleWrapper.setAlignment(Pos.TOP_RIGHT);
        } else {
            bubbleWrapper.setAlignment(Pos.TOP_LEFT);
        }

        // Sender Label (only for others and if not system)
        if (!isMe && sender != null && !sender.equalsIgnoreCase("Server") && !sender.equalsIgnoreCase("System")) {
            Label senderLabel = new Label(sender);
            senderLabel.getStyleClass().add("bubble-sender");
            bubbleWrapper.getChildren().add(senderLabel);
        }
        
        // Bubble Body
        VBox bubble = new VBox(2);
        if (isMe) {
            bubble.getStyleClass().add("bubble-me");
        } else {
            bubble.getStyleClass().add("bubble-other");
        }
        
        Label textLabel = new Label(message);
        textLabel.setWrapText(true);
        if (isMe) {
            textLabel.getStyleClass().add("bubble-text-me");
        } else {
            textLabel.getStyleClass().add("bubble-text-other");
        }
        
        // Timestamp
        String timeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        Label timeLabel = new Label(timeStr);
        timeLabel.getStyleClass().add("bubble-timestamp");
        
        bubble.getChildren().addAll(textLabel, timeLabel);
        bubbleWrapper.getChildren().add(bubble);

        // Avatar
        String avatarName = (sender != null) ? sender : "?";
        StackPane avatar = AvatarGenerator.createAvatar(avatarName, 14); // 28px diameter

        if (isMe) {
            // My avatar on the right
            getChildren().addAll(bubbleWrapper, avatar);
        } else {
            // Other avatar on the left
            getChildren().addAll(avatar, bubbleWrapper);
        }
    }
}

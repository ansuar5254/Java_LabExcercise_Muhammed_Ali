package gui;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class AvatarGenerator {
    private static final String[] COLORS = {
        "#ef4444", "#f97316", "#f59e0b", "#10b981", 
        "#06b6d4", "#3b82f6", "#6366f1", "#8b5cf6", "#ec4899"
    };

    public static StackPane createAvatar(String username, double radius) {
        StackPane avatar = new StackPane();
        
        // Clean name
        String name = (username == null || username.trim().isEmpty()) ? "?" : username.trim();

        // Get a stable color index based on username
        int colorIdx = Math.abs(name.hashCode()) % COLORS.length;
        Color color = Color.web(COLORS[colorIdx]);
        
        Circle circle = new Circle(radius);
        circle.setFill(color);
        
        String initial = name.substring(0, 1).toUpperCase();
        Label label = new Label(initial);
        label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + (radius * 0.95) + "px;");
        
        avatar.getChildren().addAll(circle, label);
        return avatar;
    }
}

package com.quanlyphongtro.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class StatCard extends VBox {

    private final Label lblTitle;
    private final Label lblValue;
    private final Label lblDesc;
    private final Label lblIcon;
    private final Label lblChange;
    private final StackPane iconPane;

    public StatCard(String icon, String title, String value, String desc, String accentColor) {
        this(icon, title, value, desc, accentColor, null);
    }

    public StatCard(String icon, String title, String value, String desc, String accentColor, String changeText) {
        super(0);
        this.getStyleClass().add("stat-card");

        // === Icon Area ===
        lblIcon = new Label(icon);
        lblIcon.getStyleClass().add("stat-card-icon");

        iconPane = new StackPane(lblIcon);
        iconPane.getStyleClass().add("stat-card-icon-pane");
        iconPane.setStyle("-fx-background-color: " + hexToRgba(accentColor, 0.12) + ";"
                + "-fx-background-radius: 14;");
        iconPane.setPrefSize(52, 52);
        iconPane.setMaxSize(52, 52);

        // Viền trái màu accent
        Rectangle accentBar = new Rectangle(4, 70);
        accentBar.setFill(Color.web(accentColor));
        accentBar.setArcWidth(4);
        accentBar.setArcHeight(4);

        // === Text Area ===
        lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-card-title");

        lblValue = new Label(value);
        lblValue.getStyleClass().add("stat-card-value");
        lblValue.setStyle("-fx-text-fill: " + accentColor + ";");

        lblDesc = new Label(desc);
        lblDesc.getStyleClass().add("stat-card-desc");

        lblChange = new Label(changeText != null ? changeText : "");
        lblChange.getStyleClass().add("stat-card-change");
        if (changeText != null) {
            if (changeText.startsWith("+")) {
                lblChange.setStyle("-fx-text-fill: #22C55E;");
            } else if (changeText.startsWith("-")) {
                lblChange.setStyle("-fx-text-fill: #EF4444;");
            }
        }

        VBox textArea = new VBox(3, lblTitle, lblValue, lblDesc);
        if (changeText != null && !changeText.isEmpty()) {
            textArea.getChildren().add(lblChange);
        }
        textArea.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(textArea, Priority.ALWAYS);

        // === Layout ===
        HBox content;
        if (icon == null || icon.trim().isEmpty()) {
            content = new HBox(16, accentBar, textArea);
        } else {
            content = new HBox(16, accentBar, iconPane, textArea);
        }
        content.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textArea, Priority.ALWAYS);

        this.getChildren().add(content);
        this.setPadding(new Insets(18, 20, 18, 20)); // Adjust left padding if no icon
        this.setAlignment(Pos.CENTER_LEFT);

        // Hover effect via mouseEntered/Exited
        this.setOnMouseEntered(e -> this.setStyle(
            "-fx-background-color: white; -fx-background-radius: 16; "
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 4); "
            + "-fx-cursor: hand;"));
        this.setOnMouseExited(e -> this.setStyle(""));
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setDesc(String desc) {
        lblDesc.setText(desc);
    }

    public void setChange(String changeText) {
        lblChange.setText(changeText);
        if (changeText.startsWith("+")) {
            lblChange.setStyle("-fx-text-fill: #22C55E;");
        } else if (changeText.startsWith("-")) {
            lblChange.setStyle("-fx-text-fill: #EF4444;");
        }
    }

    /**
     * Chuyển hex color sang rgba với opacity
     */
    private String hexToRgba(String hex, double opacity) {
        hex = hex.replace("#", "");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        return String.format("rgba(%d,%d,%d,%.2f)", r, g, b, opacity);
    }
}

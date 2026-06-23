package com.quanlyphongtro.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class SidebarComponent extends VBox {

    public enum MenuItem {
        TONG_QUAN("📊", "Tổng quan"),
        QUAN_LY_PHONG("🏠", "Quản lý phòng"),
        KHACH_THUE("👥", "Khách thuê"),
        DIEN_NUOC("⚡", "Điện nước"),
        HOA_DON("📄", "Hóa đơn");

        public final String icon;
        public final String label;
        MenuItem(String icon, String label) { this.icon = icon; this.label = label; }
    }

    private MenuItem activeItem = MenuItem.TONG_QUAN;
    private MenuItemClickListener listener;

    public interface MenuItemClickListener {
        void onMenuItemClick(MenuItem item);
    }

    public SidebarComponent() {
        super(0);
        this.getStyleClass().add("sidebar");
        this.setStyle("-fx-background-color: #0F172A; -fx-pref-width: 240; -fx-min-width: 240;");
        buildSidebar();
    }

    private void buildSidebar() {
        getChildren().clear();

        //LOGO / APP NAME
        VBox logoArea = new VBox(4);
        logoArea.setPadding(new Insets(24, 20, 20, 20));
        logoArea.setStyle("-fx-border-color: transparent transparent #1E293B transparent; -fx-border-width: 0 0 1 0;");

        Label appName = new Label("QL Phòng Trọ");
        appName.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label appVersion = new Label("v1.0 — Quản lý nhà trọ");
        appVersion.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748B;");

        logoArea.getChildren().addAll(appName, appVersion);
        VBox.setMargin(logoArea, new Insets(0, 0, 8, 0));

        // MENU LABEL
        Label menuLabel = new Label("MENU CHÍNH");
        menuLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #475569; -fx-font-weight: 700;"
            + "-fx-padding: 16 20 6 20; -fx-letter-spacing: 1;");

        //  MENU ITEMS
        VBox menuItems = new VBox(2);
        menuItems.setPadding(new Insets(0, 10, 0, 10));
        VBox.setVgrow(menuItems, Priority.ALWAYS);

        for (MenuItem item : MenuItem.values()) {
            Button btn = createMenuButton(item);
            menuItems.getChildren().add(btn);
        }

        //  USER PROFILE ở đáy
        HBox userArea = new HBox(12);
        userArea.setPadding(new Insets(16, 16, 20, 16));
        userArea.setAlignment(Pos.CENTER_LEFT);
        userArea.setStyle("-fx-border-color: #1E293B transparent transparent transparent; -fx-border-width: 1 0 0 0;");

        VBox userInfo = new VBox(2);
        Label userName = new Label("Chủ nhà trọ");
        userName.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label userRole = new Label("Quản trị viên");
        userRole.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748B;");
        userInfo.getChildren().addAll(userName, userRole);

        userArea.getChildren().addAll(userInfo);

        getChildren().addAll(logoArea, menuLabel, menuItems, userArea);
    }

    private Button createMenuButton(MenuItem item) {
        HBox content = new HBox(0);
        content.setAlignment(Pos.CENTER_LEFT);

        Label textLbl = new Label(item.label);
        textLbl.setStyle("-fx-font-size: 13.5px;");

        content.getChildren().addAll(textLbl);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 16, 10, 16));

        updateButtonStyle(btn, textLbl, item == activeItem);

        btn.setOnMouseClicked(e -> {
            activeItem = item;
            refreshAllButtons();
            if (listener != null) listener.onMenuItemClick(item);
        });

        btn.setUserData(new Object[]{item, textLbl});
        return btn;
    }

    private void updateButtonStyle(Button btn, Label textLbl, boolean isActive) {
        if (isActive) {
            btn.setStyle(
                "-fx-background-color: #2563EB; -fx-background-radius: 10;"
                + "-fx-cursor: hand; -fx-border-color: transparent;"
            );
            textLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: white; -fx-font-weight: 600;");
        } else {
            btn.setStyle(
                "-fx-background-color: transparent; -fx-background-radius: 10; -fx-cursor: hand;"
            );
            textLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #94A3B8;");
        }

        btn.setOnMouseEntered(e -> {
            if (activeItem != item(btn)) {
                btn.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 10; -fx-cursor: hand;");
                textLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #E2E8F0;");
            }
        });
        btn.setOnMouseExited(e -> {
            if (activeItem != item(btn)) {
                btn.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; -fx-cursor: hand;");
                textLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #94A3B8;");
            }
        });
    }

    @SuppressWarnings("unchecked")
    private MenuItem item(Button btn) {
        Object[] data = (Object[]) btn.getUserData();
        return (MenuItem) data[0];
    }

    private void refreshAllButtons() {
        // Tìm VBox chứa menu items (index 2)
        if (getChildren().size() > 2 && getChildren().get(2) instanceof VBox menuItems) {
            for (var node : menuItems.getChildren()) {
                if (node instanceof Button btn && btn.getUserData() instanceof Object[] data) {
                    MenuItem item = (MenuItem) data[0];
                    Label textLbl = (Label) data[1];
                    updateButtonStyle(btn, textLbl, item == activeItem);
                }
            }
        }
    }

    public void setMenuItemClickListener(MenuItemClickListener listener) {
        this.listener = listener;
    }

    public void setActiveItem(MenuItem item) {
        this.activeItem = item;
        refreshAllButtons();
    }
}

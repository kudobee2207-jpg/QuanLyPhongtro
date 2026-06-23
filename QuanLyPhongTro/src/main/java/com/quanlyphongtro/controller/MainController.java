package com.quanlyphongtro.controller;

import com.quanlyphongtro.component.SidebarComponent;
import com.quanlyphongtro.controller.DashboardController;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class MainController {

    private final BorderPane root;
    private final SidebarComponent sidebar;
    private DashboardController dashboardController;
    private final StackPane contentArea;

    public MainController() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F8FAFC;");

        // Sidebar bên trái
        sidebar = new SidebarComponent();
        root.setLeft(sidebar);

        // Khu vực nội dung
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #F8FAFC;");
        root.setCenter(contentArea);

        // Navigation
        sidebar.setMenuItemClickListener(this::navigateTo);

        // Mặc định hiển thị Dashboard
        navigateTo(SidebarComponent.MenuItem.TONG_QUAN);
    }

    private PhongController phongController;
    private KhachThueController khachThueController;
    private DienNuocController dienNuocController;
    private HoaDonController hoaDonController;

    private void navigateTo(SidebarComponent.MenuItem item) {
        sidebar.setActiveItem(item);
        contentArea.getChildren().clear();

        switch (item) {
            case TONG_QUAN -> {
                if (dashboardController == null) {
                    dashboardController = new DashboardController();
                }
                contentArea.getChildren().add(dashboardController.getView());
            }
            case QUAN_LY_PHONG -> {
                if (phongController == null) phongController = new PhongController();
                contentArea.getChildren().add(phongController.getView());
            }
            case KHACH_THUE -> {
                if (khachThueController == null) khachThueController = new KhachThueController();
                contentArea.getChildren().add(khachThueController.getView());
            }
            case DIEN_NUOC -> {
                if (dienNuocController == null) dienNuocController = new DienNuocController();
                contentArea.getChildren().add(dienNuocController.getView());
            }
            case HOA_DON -> {
                if (hoaDonController == null) hoaDonController = new HoaDonController();
                contentArea.getChildren().add(hoaDonController.getView());
            }
        }
    }

    private void showPlaceholder(String icon, String title, String subtitle) {
        VBox placeholder = new VBox(16);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setStyle("-fx-background-color: #F8FAFC;");

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 64px;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B;");

        Label comingSoon = new Label("Tính năng này sẽ được thêm vào phiên bản tiếp theo");
        comingSoon.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        placeholder.getChildren().addAll(iconLbl, titleLbl, subLbl, comingSoon);
        contentArea.getChildren().add(placeholder);
    }

    public BorderPane getRoot() {
        return root;
    }
}

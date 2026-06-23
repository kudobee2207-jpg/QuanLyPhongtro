package com.quanlyphongtro;

import com.quanlyphongtro.controller.MainController;
import com.quanlyphongtro.database.DatabaseInitializer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Khởi tạo database và dữ liệu mẫu
        DatabaseInitializer.initialize();

        // Tạo giao diện chính
        MainController mainController = new MainController();
        Scene scene = new Scene(mainController.getRoot(), 1400, 850);

        // Load CSS
        String cssPath = getClass().getResource("/css/style.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        // Cấu hình cửa sổ
        stage.setTitle("Phần Mềm Quản Lý Phòng Trọ");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);

        // Căn giữa màn hình
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        stage.setX((screenBounds.getWidth() - 1400) / 2);
        stage.setY((screenBounds.getHeight() - 850) / 2);

        // Maximize khi khởi động
        stage.setMaximized(true);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

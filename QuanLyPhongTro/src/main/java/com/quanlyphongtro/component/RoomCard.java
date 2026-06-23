package com.quanlyphongtro.component;

import com.quanlyphongtro.model.Phong;
import com.quanlyphongtro.util.CurrencyFormatter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;

import java.util.function.Consumer;

public class RoomCard extends VBox {

    private static final String COLOR_TRONG = "#22C55E";
    private static final String COLOR_DA_THUE = "#3B82F6";
    private static final String COLOR_DAT_COC = "#F59E0B";
    private static final String COLOR_NO_TIEN = "#EF4444";
    private static final String COLOR_DANG_SUA = "#94A3B8";

    private final Phong phong;

    public RoomCard(Phong phong, Consumer<Phong> onClickHandler) {
        super(6);
        this.phong = phong;
        this.getStyleClass().add("room-card");

        String accentColor = getAccentColor(phong.getTrangThai());
        String bgColor = getBgColor(phong.getTrangThai());

        // thẻ phong cách
        this.setStyle(
            "-fx-background-color: " + bgColor + ";"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: " + accentColor + ";"
            + "-fx-border-width: 1.5;"
            + "-fx-border-radius: 14;"
            + "-fx-cursor: hand;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0, 0, 2);"
        );
        this.setPadding(new Insets(14, 14, 12, 14));
        this.setMinWidth(160);
        this.setPrefWidth(180);

        // Tên phòng + Badge trạng thái
        Label lblTenPhong = new Label(phong.getTenPhong());
        lblTenPhong.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;"
        );

        Circle dot = new Circle(5);
        dot.setStyle("-fx-fill: " + accentColor + ";");

        Label lblTrangThai = new Label(phong.getTrangThai().getTenHienThi());
        lblTrangThai.setStyle(
            "-fx-font-size: 10px; -fx-text-fill: " + accentColor + ";"
            + "-fx-font-weight: 600; -fx-background-color: " + hexToRgba(accentColor, 0.12) + ";"
            + "-fx-background-radius: 6; -fx-padding: 2 7 2 7;"
        );

        HBox headerRow = new HBox(6, dot, lblTenPhong);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(lblTenPhong, Priority.ALWAYS);

        HBox badgeRow = new HBox(lblTrangThai);
        badgeRow.setAlignment(Pos.CENTER_LEFT);

        //Tên khách thuê
        String tenKhach = phong.getTenKhachThue() != null ? phong.getTenKhachThue() : "Chưa có khách";
        Label lblKhach = new Label(tenKhach);
        lblKhach.setStyle(
            "-fx-font-size: 11.5px; -fx-text-fill: " 
            + (phong.getTenKhachThue() != null ? "#334155" : "#94A3B8") + ";"
        );
        lblKhach.setWrapText(true);

        //Dòng 3: Giá thuê
        Label lblGia = new Label(CurrencyFormatter.format(phong.getGiaThue()));
        lblGia.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569; -fx-font-weight: 600;");

        //Dòng 4: Số người
        Label lblNguoi = new Label(phong.getSoNguoiHienTai() + "/" + phong.getSoNguoiToiDa() + " người");
        lblNguoi.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");

        this.getChildren().addAll(headerRow, badgeRow, new Separator(), lblKhach, lblGia, lblNguoi);

        //Công nợ
        if (phong.getConNo() > 0) {
            Label lblNo = new Label("Nợ " + CurrencyFormatter.formatShort(phong.getConNo()));
            lblNo.setStyle(
                "-fx-font-size: 11px; -fx-text-fill: #EF4444; -fx-font-weight: 600;"
                + "-fx-background-color: rgba(239,68,68,0.08); -fx-background-radius: 5;"
                + "-fx-padding: 2 6 2 6;"
            );
            this.getChildren().add(lblNo);
        }

        //Hover & Click
        this.setOnMouseEntered(e -> this.setStyle(
            "-fx-background-color: " + bgColor + ";"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: " + accentColor + ";"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 14;"
            + "-fx-cursor: hand;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.14), 12, 0, 0, 4);"
            + "-fx-translate-y: -2;"
        ));

        this.setOnMouseExited(e -> this.setStyle(
            "-fx-background-color: " + bgColor + ";"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: " + accentColor + ";"
            + "-fx-border-width: 1.5;"
            + "-fx-border-radius: 14;"
            + "-fx-cursor: hand;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0, 0, 2);"
        ));

        this.setOnMouseClicked(e -> {
            if (onClickHandler != null) onClickHandler.accept(phong);
        });
    }

    private String getAccentColor(Phong.TrangThai trangThai) {
        return switch (trangThai) {
            case TRONG -> COLOR_TRONG;
            case DA_THUE -> COLOR_DA_THUE;
            case DAT_COC -> COLOR_DAT_COC;
            case NO_TIEN -> COLOR_NO_TIEN;
            case DANG_SUA -> COLOR_DANG_SUA;
        };
    }

    private String getBgColor(Phong.TrangThai trangThai) {
        return switch (trangThai) {
            case TRONG -> "#F0FDF4";
            case DA_THUE -> "#EFF6FF";
            case DAT_COC -> "#FFFBEB";
            case NO_TIEN -> "#FEF2F2";
            case DANG_SUA -> "#F8FAFC";
        };
    }

    private String hexToRgba(String hex, double opacity) {
        hex = hex.replace("#", "");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        return String.format("rgba(%d,%d,%d,%.2f)", r, g, b, opacity);
    }

    // Separator đơn giản
    private static class Separator extends Region {
        public Separator() {
            setStyle("-fx-background-color: #E2E8F0; -fx-pref-height: 1; -fx-min-height: 1;");
            setMaxWidth(Double.MAX_VALUE);
            VBox.setMargin(this, new Insets(2, 0, 2, 0));
        }
    }
}

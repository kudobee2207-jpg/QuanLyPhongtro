package com.quanlyphongtro.controller;

import com.quanlyphongtro.model.DienNuoc;
import com.quanlyphongtro.service.DienNuocService;
import com.quanlyphongtro.util.CurrencyFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.Optional;

public class DienNuocController {

    private final DienNuocService dienNuocService = new DienNuocService();
    private final ObservableList<DienNuoc> tableData = FXCollections.observableArrayList();

    private VBox root;
    private TableView<DienNuoc> tableView;
    private ComboBox<Integer> cbThang;
    private ComboBox<Integer> cbNam;

    public DienNuocController() {
        buildUI();
        loadData();
    }

    public VBox getView() {
        return root;
    }

    private void buildUI() {
        root = new VBox(20);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #F8FAFC;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleArea = new VBox(4);
        Label title = new Label("Chỉ số Điện & Nước");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Ghi nhận và quản lý chỉ số điện nước tiêu thụ hàng tháng của các phòng");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        titleArea.getChildren().addAll(title, subtitle);

        header.getChildren().add(titleArea);

        // Filter Bar (Chọn tháng / năm để ghi chỉ số)
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label lblThang = new Label("Tháng:");
        lblThang.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        cbThang = new ComboBox<>();
        cbThang.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
        cbThang.setValue(LocalDate.now().getMonthValue());
        cbThang.setPrefWidth(90);

        Label lblNam = new Label("Năm:");
        lblNam.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        cbNam = new ComboBox<>();
        int currentYear = LocalDate.now().getYear();
        cbNam.setItems(FXCollections.observableArrayList(currentYear - 2, currentYear - 1, currentYear, currentYear + 1));
        cbNam.setValue(currentYear);
        cbNam.setPrefWidth(100);

        Button btnLoad = new Button("Xem danh sách");
        btnLoad.getStyleClass().add("btn-primary");
        btnLoad.setOnAction(e -> loadData());

        Button btnRefresh = new Button("Tải lại");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> {
            cbThang.setValue(LocalDate.now().getMonthValue());
            cbNam.setValue(LocalDate.now().getYear());
            loadData();
        });

        filterBar.getChildren().addAll(lblThang, cbThang, lblNam, cbNam, btnLoad, btnRefresh);

        // TableView
        setupTableView();

        VBox tableContainer = new VBox(16);
        tableContainer.getStyleClass().add("card");
        tableContainer.getChildren().addAll(filterBar, tableView);
        VBox.setVgrow(tableContainer, Priority.ALWAYS);

        root.getChildren().addAll(header, tableContainer);
    }

    private void setupTableView() {
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        TableColumn<DienNuoc, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTenPhong()));
        colPhong.setPrefWidth(100);

        TableColumn<DienNuoc, String> colDienCu = new TableColumn<>("Số Điện Cũ");
        colDienCu.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getChiSoDienCu())));
        colDienCu.setStyle("-fx-alignment: CENTER;");

        TableColumn<DienNuoc, String> colDienMoi = new TableColumn<>("Số Điện Mới");
        colDienMoi.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getChiSoDienMoi())));
        colDienMoi.setStyle("-fx-alignment: CENTER;");

        TableColumn<DienNuoc, String> colDienTieuThu = new TableColumn<>("Điện tiêu thụ (kWh)");
        colDienTieuThu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDienSuDung() + " kWh"));
        colDienTieuThu.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        TableColumn<DienNuoc, String> colNuocCu = new TableColumn<>("Số Nước Cũ");
        colNuocCu.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getChiSoNuocCu())));
        colNuocCu.setStyle("-fx-alignment: CENTER;");

        TableColumn<DienNuoc, String> colNuocMoi = new TableColumn<>("Số Nước Mới");
        colNuocMoi.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getChiSoNuocMoi())));
        colNuocMoi.setStyle("-fx-alignment: CENTER;");

        TableColumn<DienNuoc, String> colNuocTieuThu = new TableColumn<>("Nước tiêu thụ (m³)");
        colNuocTieuThu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNuocSuDung() + " m³"));
        colNuocTieuThu.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        TableColumn<DienNuoc, String> colTienDuKien = new TableColumn<>("Thành tiền tạm tính");
        colTienDuKien.setCellValueFactory(data -> {
            double total = data.getValue().getTienDien() + data.getValue().getTienNuoc();
            return new SimpleStringProperty(CurrencyFormatter.format(total));
        });
        colTienDuKien.setPrefWidth(150);

        TableColumn<DienNuoc, Void> colAction = new TableColumn<>("Thao tác");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnGhi = new Button("Ghi số");
            private final HBox pane = new HBox(btnGhi);

            {
                btnGhi.getStyleClass().add("btn-primary");
                btnGhi.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                btnGhi.setOnAction(e -> {
                    DienNuoc dn = getTableView().getItems().get(getIndex());
                    showGhiSoDialog(dn);
                });
                pane.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(pane);
            }
        });
        colAction.setPrefWidth(100);
        colAction.setSortable(false);

        tableView.getColumns().addAll(colPhong, colDienCu, colDienMoi, colDienTieuThu, colNuocCu, colNuocMoi, colNuocTieuThu, colTienDuKien, colAction);
        tableView.setItems(tableData);
    }

    private void loadData() {
        int thang = cbThang.getValue();
        int nam = cbNam.getValue();
        tableData.setAll(dienNuocService.getDienNuocByThangNam(thang, nam));
    }

    private void showGhiSoDialog(DienNuoc dn) {
        Dialog<DienNuoc> dialog = new Dialog<>();
        dialog.setTitle("Ghi chỉ số Điện & Nước - Phòng " + dn.getTenPhong());
        dialog.setHeaderText("Tháng " + dn.getThang() + " / Năm " + dn.getNam());

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Điện
        Label lblDienCu = new Label(String.valueOf(dn.getChiSoDienCu()));
        lblDienCu.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        TextField txtDienMoi = new TextField(String.valueOf(dn.getChiSoDienMoi()));
        TextField txtGiaDien = new TextField(String.valueOf((int)dn.getDonGiaDien()));

        // Nước
        Label lblNuocCu = new Label(String.valueOf(dn.getChiSoNuocCu()));
        lblNuocCu.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        TextField txtNuocMoi = new TextField(String.valueOf(dn.getChiSoNuocMoi()));
        TextField txtGiaNuoc = new TextField(String.valueOf((int)dn.getDonGiaNuoc()));

        // Nhãn tính toán động
        Label lblDienTieuThu = new Label("0 kWh");
        Label lblNuocTieuThu = new Label("0 m³");
        Label lblThanhTien = new Label("0 đ");
        lblThanhTien.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

        // Bộ tính tiền tự động
        Runnable updateCalcs = () -> {
            try {
                int dienMoi = Integer.parseInt(txtDienMoi.getText().trim());
                int nuocMoi = Integer.parseInt(txtNuocMoi.getText().trim());
                double giaDien = Double.parseDouble(txtGiaDien.getText().trim());
                double giaNuoc = Double.parseDouble(txtGiaNuoc.getText().trim());

                int dienSuDung = Math.max(0, dienMoi - dn.getChiSoDienCu());
                int nuocSuDung = Math.max(0, nuocMoi - dn.getChiSoNuocCu());

                lblDienTieuThu.setText(dienSuDung + " kWh");
                lblNuocTieuThu.setText(nuocSuDung + " m³");

                double total = (dienSuDung * giaDien) + (nuocSuDung * giaNuoc);
                lblThanhTien.setText(CurrencyFormatter.format(total));
            } catch (NumberFormatException ignored) {}
        };

        txtDienMoi.textProperty().addListener((o, oldVal, newVal) -> updateCalcs.run());
        txtNuocMoi.textProperty().addListener((o, oldVal, newVal) -> updateCalcs.run());
        txtGiaDien.textProperty().addListener((o, oldVal, newVal) -> updateCalcs.run());
        txtGiaNuoc.textProperty().addListener((o, oldVal, newVal) -> updateCalcs.run());

        // Giao diện lưới
        Label lblDienHeader = new Label("CHỈ SỐ ĐIỆN");
        lblDienHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        grid.add(lblDienHeader, 0, 0, 2, 1);
        grid.add(new Label("Số điện cũ:"), 0, 1); grid.add(lblDienCu, 1, 1);
        grid.add(new Label("Số điện mới:"), 0, 2); grid.add(txtDienMoi, 1, 2);
        grid.add(new Label("Đơn giá điện (đ/kWh):"), 0, 3); grid.add(txtGiaDien, 1, 3);
        grid.add(new Label("Điện năng tiêu thụ:"), 0, 4); grid.add(lblDienTieuThu, 1, 4);

        grid.add(new Separator(), 0, 5, 2, 1);

        Label lblNuocHeader = new Label("CHỈ SỐ NƯỚC");
        lblNuocHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        grid.add(lblNuocHeader, 0, 6, 2, 1);
        grid.add(new Label("Số nước cũ:"), 0, 7); grid.add(lblNuocCu, 1, 7);
        grid.add(new Label("Số nước mới:"), 0, 8); grid.add(txtNuocMoi, 1, 8);
        grid.add(new Label("Đơn giá nước (đ/m³):"), 0, 9); grid.add(txtGiaNuoc, 1, 9);
        grid.add(new Label("Nước tiêu thụ:"), 0, 10); grid.add(lblNuocTieuThu, 1, 10);

        grid.add(new Separator(), 0, 11, 2, 1);
        grid.add(new Label("TỔNG TIỀN DỊCH VỤ:"), 0, 12); grid.add(lblThanhTien, 1, 12);

        updateCalcs.run(); // Khởi chạy lần đầu

        dialog.getDialogPane().setContent(grid);
        ButtonType btnLuu = new ButtonType("Lưu chỉ số", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnLuu, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnLuu) {
                try {
                    int dienMoi = Integer.parseInt(txtDienMoi.getText().trim());
                    int nuocMoi = Integer.parseInt(txtNuocMoi.getText().trim());
                    double giaDien = Double.parseDouble(txtGiaDien.getText().trim());
                    double giaNuoc = Double.parseDouble(txtGiaNuoc.getText().trim());

                    if (dienMoi < dn.getChiSoDienCu() || nuocMoi < dn.getChiSoNuocCu()) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Chỉ số mới không được nhỏ hơn chỉ số cũ!");
                        alert.showAndWait();
                        return null;
                    }

                    dn.setChiSoDienMoi(dienMoi);
                    dn.setChiSoNuocMoi(nuocMoi);
                    dn.setDonGiaDien(giaDien);
                    dn.setDonGiaNuoc(giaNuoc);
                    return dn;
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Vui lòng nhập các chỉ số là số nguyên hợp lệ!");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });

        Optional<DienNuoc> result = dialog.showAndWait();
        result.ifPresent(updated -> {
            boolean success = dienNuocService.saveDienNuoc(updated);
            if (success) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi lưu chỉ số điện nước vào Database.").showAndWait();
            }
        });
    }
}

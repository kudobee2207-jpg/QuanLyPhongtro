package com.quanlyphongtro.controller;

import com.quanlyphongtro.model.HoaDon;
import com.quanlyphongtro.model.Phong;
import com.quanlyphongtro.service.HoaDonService;
import com.quanlyphongtro.service.PhongService;
import com.quanlyphongtro.service.DienNuocService;
import com.quanlyphongtro.model.DienNuoc;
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

public class HoaDonController {

    private final HoaDonService hoaDonService = new HoaDonService();
    private final PhongService phongService = new PhongService();
    private final DienNuocService dienNuocService = new DienNuocService();
    
    private final ObservableList<HoaDon> masterData = FXCollections.observableArrayList();
    private final ObservableList<HoaDon> filteredData = FXCollections.observableArrayList();

    private VBox root;
    private TableView<HoaDon> tableView;
    private ComboBox<Integer> cbThang;
    private ComboBox<Integer> cbNam;
    private ComboBox<String> cbTrangThai;

    public HoaDonController() {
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
        Label title = new Label("Quản lý Hóa Đơn");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Lập hóa đơn hàng tháng, quản lý thanh toán, công nợ và in hóa đơn chi tiết");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        titleArea.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnBulkGenerate = new Button("Tính tiền hàng loạt");
        btnBulkGenerate.getStyleClass().add("btn-primary");
        btnBulkGenerate.setOnAction(e -> showBulkGenerateDialog());

        header.getChildren().addAll(titleArea, spacer, btnBulkGenerate);

        // Filter Bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label lblThang = new Label("Tháng:");
        lblThang.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        cbThang = new ComboBox<>();
        cbThang.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
        cbThang.setValue(LocalDate.now().getMonthValue());
        cbThang.setPrefWidth(80);
        cbThang.valueProperty().addListener((o, ov, nv) -> filterData());

        Label lblNam = new Label("Năm:");
        lblNam.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        cbNam = new ComboBox<>();
        int currentYear = LocalDate.now().getYear();
        cbNam.setItems(FXCollections.observableArrayList(currentYear - 2, currentYear - 1, currentYear, currentYear + 1));
        cbNam.setValue(currentYear);
        cbNam.setPrefWidth(90);
        cbNam.valueProperty().addListener((o, ov, nv) -> filterData());

        Label lblTrangThai = new Label("Trạng thái:");
        lblTrangThai.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        cbTrangThai = new ComboBox<>();
        cbTrangThai.setItems(FXCollections.observableArrayList("Tất cả", "Chưa thanh toán", "Đã thanh toán", "Quá hạn"));
        cbTrangThai.setValue("Tất cả");
        cbTrangThai.setPrefWidth(150);
        cbTrangThai.valueProperty().addListener((o, ov, nv) -> filterData());

        Button btnRefresh = new Button("Tải lại");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> loadData());

        filterBar.getChildren().addAll(lblThang, cbThang, lblNam, cbNam, lblTrangThai, cbTrangThai, btnRefresh);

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

        TableColumn<HoaDon, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTenPhong()));
        colPhong.setPrefWidth(80);

        TableColumn<HoaDon, String> colKhach = new TableColumn<>("Khách thuê");
        colKhach.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTenKhachThue() != null ? data.getValue().getTenKhachThue() : "—"));
        colKhach.setPrefWidth(120);

        TableColumn<HoaDon, String> colKy = new TableColumn<>("Kỳ hóa đơn");
        colKy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getThang() + "/" + data.getValue().getNam()));
        colKy.setStyle("-fx-alignment: CENTER;");

        TableColumn<HoaDon, String> colTongTien = new TableColumn<>("Tổng Tiền");
        colTongTien.setCellValueFactory(data -> new SimpleStringProperty(CurrencyFormatter.format(data.getValue().getTongTien())));
        colTongTien.setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold;");

        TableColumn<HoaDon, String> colHan = new TableColumn<>("Hạn Đóng");
        colHan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNgayHanThanhToan() != null ? data.getValue().getNgayHanThanhToan().toString() : "—"));
        colHan.setStyle("-fx-alignment: CENTER;");

        TableColumn<HoaDon, String> colTrangThai = new TableColumn<>("Trạng Thái");
        colTrangThai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrangThai().getTenHienThi()));
        colTrangThai.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    switch (item) {
                        case "Đã thanh toán" -> badge.getStyleClass().add("badge-success");
                        case "Quá hạn" -> badge.getStyleClass().add("badge-danger");
                        default -> badge.getStyleClass().add("badge-warning");
                    }
                    setGraphic(badge);
                }
            }
        });
        colTrangThai.setStyle("-fx-alignment: CENTER;");

        // Cột Thao tác
        TableColumn<HoaDon, Void> colAction = new TableColumn<>("Thao tác");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnDetail = new Button("Chi tiết");
            private final Button btnPay = new Button("Thu tiền");
            private final Button btnDelete = new Button("Xóa");
            private final HBox pane = new HBox(6, btnDetail, btnPay, btnDelete);

            {
                btnDetail.getStyleClass().add("btn-secondary");
                btnDetail.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                btnDetail.setOnAction(e -> {
                    HoaDon hd = getTableView().getItems().get(getIndex());
                    showInvoiceDetailDialog(hd);
                });

                btnPay.getStyleClass().add("btn-success");
                btnPay.setStyle("-fx-padding: 4 8; -fx-font-size: 11px; -fx-text-fill: white;");
                btnPay.setOnAction(e -> {
                    HoaDon hd = getTableView().getItems().get(getIndex());
                    collectPayment(hd);
                });

                btnDelete.getStyleClass().add("btn-danger");
                btnDelete.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                btnDelete.setOnAction(e -> {
                    HoaDon hd = getTableView().getItems().get(getIndex());
                    deleteInvoice(hd);
                });

                pane.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HoaDon hd = getTableView().getItems().get(getIndex());
                    // Ẩn nút "Thu tiền" nếu hóa đơn đã thanh toán rồi
                    btnPay.setVisible(hd.getTrangThai() != HoaDon.TrangThai.DA_THANH_TOAN);
                    setGraphic(pane);
                }
            }
        });
        colAction.setPrefWidth(220);
        colAction.setSortable(false);

        tableView.getColumns().addAll(colPhong, colKhach, colKy, colTongTien, colHan, colTrangThai, colAction);
        tableView.setItems(filteredData);
    }

    private void loadData() {
        masterData.setAll(hoaDonService.getAllHoaDon());
        filterData();
    }

    private void filterData() {
        int selectedThang = cbThang.getValue();
        int selectedNam = cbNam.getValue();
        String selectedTrangThai = cbTrangThai.getValue();

        filteredData.clear();
        for (HoaDon hd : masterData) {
            boolean matchesThangNam = hd.getThang() == selectedThang && hd.getNam() == selectedNam;
            boolean matchesTrangThai = "Tất cả".equals(selectedTrangThai) || 
                                       hd.getTrangThai().getTenHienThi().equals(selectedTrangThai);

            if (matchesThangNam && matchesTrangThai) {
                filteredData.add(hd);
            }
        }
    }

    private void showBulkGenerateDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Tính tiền & Lập hóa đơn hàng loạt");
        dialog.setHeaderText("Hệ thống sẽ quét các phòng Đang thuê, đọc chỉ số Điện/Nước tháng được chọn \nvà tự động tạo hóa đơn tương ứng.");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        ComboBox<Integer> dialogThang = new ComboBox<>();
        dialogThang.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
        dialogThang.setValue(cbThang.getValue());
        dialogThang.setPrefWidth(100);

        ComboBox<Integer> dialogNam = new ComboBox<>();
        int currentYear = LocalDate.now().getYear();
        dialogNam.setItems(FXCollections.observableArrayList(currentYear - 2, currentYear - 1, currentYear, currentYear + 1));
        dialogNam.setValue(cbNam.getValue());
        dialogNam.setPrefWidth(120);

        grid.add(new Label("Tháng lập hóa đơn:"), 0, 0); grid.add(dialogThang, 1, 0);
        grid.add(new Label("Năm lập hóa đơn:"), 0, 1); grid.add(dialogNam, 1, 1);

        dialog.getDialogPane().setContent(grid);
        ButtonType btnRun = new ButtonType("Bắt đầu tính tiền", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRun, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnRun) {
                int thang = dialogThang.getValue();
                int nam = dialogNam.getValue();
                
                int count = hoaDonService.generateBulkHoaDon(thang, nam);
                Alert resultAlert = new Alert(Alert.AlertType.INFORMATION);
                resultAlert.setTitle("Kết quả tính tiền");
                resultAlert.setHeaderText(null);
                resultAlert.setContentText("Tính tiền thành công! Đã sinh ra " + count + " hóa đơn mới cho tháng " + thang + "/" + nam + ".");
                resultAlert.showAndWait();
                
                // Cập nhật lại bộ lọc chính theo tháng năm được chọn
                cbThang.setValue(thang);
                cbNam.setValue(nam);
                loadData();
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void collectPayment(HoaDon hd) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận thu tiền");
        alert.setHeaderText("Hóa đơn Phòng " + hd.getTenPhong() + " - Tháng " + hd.getThang() + "/" + hd.getNam());
        alert.setContentText("Xác nhận khách hàng " + hd.getTenKhachThue() + " đã đóng đủ số tiền: " + CurrencyFormatter.format(hd.getTongTien()) + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = hoaDonService.updateTrangThai(hd.getId(), "Đã thanh toán", LocalDate.now());
            if (success) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi cập nhật thanh toán.").showAndWait();
            }
        }
    }

    private void deleteInvoice(HoaDon hd) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa hóa đơn Phòng " + hd.getTenPhong());
        alert.setContentText("Bạn có chắc chắn muốn xóa hóa đơn tháng " + hd.getThang() + "/" + hd.getNam() + "? Hành động này không thể hoàn tác.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (hoaDonService.deleteHoaDon(hd.getId())) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi xóa hóa đơn.").showAndWait();
            }
        }
    }

    private void showInvoiceDetailDialog(HoaDon hd) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Hóa Đơn Chi Tiết - Phòng " + hd.getTenPhong());
        dialog.setHeaderText(null);

        // Lấy thông tin chỉ số điện nước thực tế của phòng tháng này để hiển thị trên hóa đơn
        DienNuoc dn = dienNuocService.getDienNuocByPhongThangNam(hd.getPhongId(), hd.getThang(), hd.getNam());
        int dienCu = dn != null ? dn.getChiSoDienCu() : 0;
        int dienMoi = dn != null ? dn.getChiSoDienMoi() : 0;
        int dienSuDung = dn != null ? dn.getDienSuDung() : 0;
        double donGiaDien = dn != null ? dn.getDonGiaDien() : 3500;

        int nuocCu = dn != null ? dn.getChiSoNuocCu() : 0;
        int nuocMoi = dn != null ? dn.getChiSoNuocMoi() : 0;
        int nuocSuDung = dn != null ? dn.getNuocSuDung() : 0;
        double donGiaNuoc = dn != null ? dn.getDonGiaNuoc() : 15000;

        VBox billPane = new VBox(15);
        billPane.setPadding(new Insets(30));
        billPane.setPrefWidth(450);
        billPane.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-width: 1; -fx-border-radius: 8;");

        // Header Biên nhận
        VBox receiptHeader = new VBox(6);
        receiptHeader.setAlignment(Pos.CENTER);
        Label shopName = new Label("NHÀ TRỌ HIỆN ĐẠI SAAS");
        shopName.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1E293B;");
        Label billTitle = new Label("HÓA ĐƠN TIỀN PHÒNG & DỊCH VỤ");
        billTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #2563EB;");
        Label billSub = new Label("Kỳ thanh toán: Tháng " + hd.getThang() + " / " + hd.getNam());
        billSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        receiptHeader.getChildren().addAll(shopName, billTitle, billSub);

        // Thông tin khách
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(10);
        infoGrid.setVgap(8);
        infoGrid.setPadding(new Insets(10, 0, 10, 0));
        infoGrid.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        infoGrid.add(new Label("Phòng trọ:"), 0, 0);
        Label txtPhong = new Label("Phòng " + hd.getTenPhong());
        txtPhong.setStyle("-fx-font-weight: bold;");
        infoGrid.add(txtPhong, 1, 0);

        infoGrid.add(new Label("Khách thuê:"), 0, 1);
        Label txtKhach = new Label(hd.getTenKhachThue());
        txtKhach.setStyle("-fx-font-weight: bold;");
        infoGrid.add(txtKhach, 1, 1);

        infoGrid.add(new Label("Ngày tạo:"), 0, 2);
        infoGrid.add(new Label(hd.getNgayTao() != null ? hd.getNgayTao().toString() : LocalDate.now().toString()), 1, 2);
        
        infoGrid.add(new Label("Hạn thanh toán:"), 0, 3);
        Label txtHan = new Label(hd.getNgayHanThanhToan() != null ? hd.getNgayHanThanhToan().toString() : "—");
        txtHan.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
        infoGrid.add(txtHan, 1, 3);

        // Bảng kê dịch vụ chi tiết
        VBox detailsContainer = new VBox(10);
        detailsContainer.setPadding(new Insets(10, 0, 10, 0));

        // Tiêu đề bảng
        HBox detailHeader = new HBox();
        Label lblMoTaH = new Label("Mô tả dịch vụ");
        lblMoTaH.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        Label lblThanhTienH = new Label("Thành tiền");
        lblThanhTienH.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        Region spacerH = new Region();
        HBox.setHgrow(spacerH, Priority.ALWAYS);
        detailHeader.getChildren().addAll(lblMoTaH, spacerH, lblThanhTienH);
        detailsContainer.getChildren().add(detailHeader);

        // 1. Tiền phòng
        addInvoiceRow(detailsContainer, "Tiền phòng", CurrencyFormatter.format(hd.getTienPhong()));

        // 2. Tiền điện
        String dienDetail = String.format("Tiền điện (%d → %d = %d kWh x %s)", 
                dienCu, dienMoi, dienSuDung, CurrencyFormatter.format(donGiaDien));
        addInvoiceRow(detailsContainer, dienDetail, CurrencyFormatter.format(hd.getTienDien()));

        // 3. Tiền nước
        String nuocDetail = String.format("Tiền nước (%d → %d = %d m³ x %s)", 
                nuocCu, nuocMoi, nuocSuDung, CurrencyFormatter.format(donGiaNuoc));
        addInvoiceRow(detailsContainer, nuocDetail, CurrencyFormatter.format(hd.getTienNuoc()));

        // 4. Phụ phí khác
        if (hd.getPhiDichVuKhac() > 0) {
            addInvoiceRow(detailsContainer, "Dịch vụ khác / Phụ phí", CurrencyFormatter.format(hd.getPhiDichVuKhac()));
        }

        // Tổng cộng
        HBox totalRow = new HBox();
        totalRow.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0; -fx-padding: 12 0 0 0;");
        Label lblTotal = new Label("TỔNG CỘNG:");
        lblTotal.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1E293B;");
        Label valTotal = new Label(CurrencyFormatter.format(hd.getTongTien()));
        valTotal.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #2563EB;");
        Region spacerT = new Region();
        HBox.setHgrow(spacerT, Priority.ALWAYS);
        totalRow.getChildren().addAll(lblTotal, spacerT, valTotal);
        detailsContainer.getChildren().add(totalRow);

        // Footer hóa đơn
        VBox billFooter = new VBox(6);
        billFooter.setAlignment(Pos.CENTER);
        billFooter.setPadding(new Insets(15, 0, 0, 0));
        
        Label statusLbl = new Label("Trạng thái: " + hd.getTrangThai().getTenHienThi().toUpperCase());
        if (hd.getTrangThai() == HoaDon.TrangThai.DA_THANH_TOAN) {
            statusLbl.setStyle("-fx-text-fill: #22C55E; -fx-font-weight: bold;");
        } else {
            statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
        }
        
        Label footerNote = new Label("Cảm ơn Quý khách! Vui lòng thanh toán đúng hạn.");
        footerNote.setStyle("-fx-font-style: italic; -fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        billFooter.getChildren().addAll(statusLbl, footerNote);

        billPane.getChildren().addAll(receiptHeader, infoGrid, detailsContainer, billFooter);

        dialog.getDialogPane().setContent(billPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void addInvoiceRow(VBox container, String text, String price) {
        HBox row = new HBox();
        Label lblText = new Label(text);
        lblText.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
        Label lblPrice = new Label(price);
        lblPrice.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold; -fx-font-size: 13px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(lblText, spacer, lblPrice);
        container.getChildren().add(row);
    }
}

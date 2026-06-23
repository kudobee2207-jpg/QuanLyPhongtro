package com.quanlyphongtro.controller;

import com.quanlyphongtro.model.Phong;
import com.quanlyphongtro.service.PhongService;
import com.quanlyphongtro.util.CurrencyFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;

public class PhongController {

    private final PhongService phongService = new PhongService();
    private ObservableList<Phong> masterData = FXCollections.observableArrayList();
    private ObservableList<Phong> filteredData = FXCollections.observableArrayList();

    private VBox root;
    private TableView<Phong> tableView;
    private TextField searchField;
    private ComboBox<String> filterStatus;

    public PhongController() {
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

        // Header (Tiêu đề + Nút thêm mới)
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleArea = new VBox(4);
        Label title = new Label("Quản lý phòng");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Danh sách phòng, trạng thái và giá thuê");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        titleArea.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button("+ Thêm phòng mới");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> showAddEditDialog(null));

        header.getChildren().addAll(titleArea, spacer, btnAdd);

        // Filter Bar (Tìm kiếm + Bộ lọc)
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("Tìm theo tên phòng hoặc mô tả...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, oldV, newV) -> filterData());

        filterStatus = new ComboBox<>();
        filterStatus.getItems().addAll("Tất cả trạng thái", "Trống", "Đã thuê", "Đặt cọc", "Nợ tiền", "Đang sửa");
        filterStatus.setValue("Tất cả trạng thái");
        filterStatus.setPrefWidth(160);
        filterStatus.setOnAction(e -> filterData());

        Button btnRefresh = new Button("Tải lại");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> loadData());

        filterBar.getChildren().addAll(searchField, filterStatus, btnRefresh);

        // Bảng dữ liệu (TableView)
        setupTableView();

        // Card Container bọc bảng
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

        TableColumn<Phong, String> colTen = new TableColumn<>("Tên Phòng");
        colTen.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTenPhong()));
        colTen.setPrefWidth(100);

        TableColumn<Phong, String> colGia = new TableColumn<>("Giá Thuê");
        colGia.setCellValueFactory(data -> new SimpleStringProperty(CurrencyFormatter.format(data.getValue().getGiaThue())));
        colGia.setPrefWidth(120);

        TableColumn<Phong, String> colDienTich = new TableColumn<>("Diện Tích");
        colDienTich.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDienTich() + " m²"));
        colDienTich.setPrefWidth(90);

        TableColumn<Phong, String> colKhach = new TableColumn<>("Khách Thuê");
        colKhach.setCellValueFactory(data -> {
            String tenKhach = data.getValue().getTenKhachThue();
            return new SimpleStringProperty(tenKhach != null ? tenKhach : "—");
        });
        colKhach.setPrefWidth(150);

        TableColumn<Phong, String> colTrangThai = new TableColumn<>("Trạng Thái");
        colTrangThai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrangThai().getTenHienThi()));
        colTrangThai.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    String colorClass = switch (item) {
                        case "Trống" -> "badge-success";
                        case "Đã thuê" -> "badge-info";
                        case "Đặt cọc", "Đang sửa" -> "badge-warning";
                        case "Nợ tiền" -> "badge-danger";
                        default -> "badge-info";
                    };
                    badge.getStyleClass().add(colorClass);
                    setGraphic(badge);
                }
            }
        });
        colTrangThai.setPrefWidth(100);

        // Cột thao tác (Sửa / Xóa)
        TableColumn<Phong, Void> colAction = new TableColumn<>("Thao tác");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("Sửa");
            private final Button btnDelete = new Button("Xóa");
            private final HBox pane = new HBox(8, btnEdit, btnDelete);

            {
                btnEdit.getStyleClass().add("btn-secondary");
                btnEdit.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");
                btnDelete.getStyleClass().add("btn-danger");
                btnDelete.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");

                btnEdit.setOnAction(e -> {
                    Phong p = getTableView().getItems().get(getIndex());
                    showAddEditDialog(p);
                });

                btnDelete.setOnAction(e -> {
                    Phong p = getTableView().getItems().get(getIndex());
                    deletePhong(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
        colAction.setPrefWidth(150);
        colAction.setSortable(false);

        tableView.getColumns().addAll(colTen, colGia, colDienTich, colKhach, colTrangThai, colAction);
        tableView.setItems(filteredData);
    }

    private void loadData() {
        try {
            java.util.List<Phong> list = phongService.getAllPhong();
            if (list.isEmpty() && !com.quanlyphongtro.database.DatabaseConnection.testConnection()) {
                tableView.setPlaceholder(new Label("LỖI KẾT NỐI DATABASE. Vui lòng kiểm tra file db_error.txt trong thư mục project!"));
            } else if (list.isEmpty()) {
                tableView.setPlaceholder(new Label("Chưa có dữ liệu phòng."));
            }
            masterData.setAll(list);
            filterData();
        } catch (Exception e) {
            tableView.setPlaceholder(new Label("Lỗi: " + e.getMessage()));
        }
    }

    private void filterData() {
        String searchText = searchField.getText().toLowerCase();
        String statusFilter = filterStatus.getValue();

        filteredData.clear();
        for (Phong p : masterData) {
            boolean matchSearch = searchText.isEmpty() ||
                                  p.getTenPhong().toLowerCase().contains(searchText) ||
                                  (p.getMoTa() != null && p.getMoTa().toLowerCase().contains(searchText));
                                  
            boolean matchStatus = statusFilter.equals("Tất cả trạng thái") ||
                                  p.getTrangThai().getTenHienThi().equals(statusFilter);

            if (matchSearch && matchStatus) {
                filteredData.add(p);
            }
        }
    }

    private void deletePhong(Phong p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa phòng " + p.getTenPhong());
        alert.setContentText("Bạn có chắc chắn muốn xóa phòng này không? Các dữ liệu liên quan có thể bị ảnh hưởng.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (phongService.deletePhong(p.getId())) {
                loadData();
            } else {
                Alert err = new Alert(Alert.AlertType.ERROR, "Không thể xóa phòng. Có thể phòng đã có hợp đồng hoặc hóa đơn liên quan.");
                err.showAndWait();
            }
        }
    }

    private void showAddEditDialog(Phong phong) {
        boolean isEdit = (phong != null);
        Dialog<Phong> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Sửa phòng" : "Thêm phòng mới");
        dialog.setHeaderText(null);

        // UI Components
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField txtTen = new TextField(isEdit ? phong.getTenPhong() : "");
        TextField txtGia = new TextField(isEdit ? String.format("%.0f", phong.getGiaThue()) : "");
        TextField txtDienTich = new TextField(isEdit ? String.valueOf(phong.getDienTich()) : "");
        TextField txtTang = new TextField(isEdit ? phong.getTang() : "");
        
        ComboBox<Phong.TrangThai> cbTrangThai = new ComboBox<>();
        cbTrangThai.getItems().addAll(Phong.TrangThai.values());
        cbTrangThai.setValue(isEdit ? phong.getTrangThai() : Phong.TrangThai.TRONG);
        if (isEdit && phong.getTrangThai() == Phong.TrangThai.DA_THUE) {
            cbTrangThai.setDisable(true); // Không cho sửa trạng thái nếu đang có người ở
        }

        grid.add(new Label("Tên phòng:"), 0, 0); grid.add(txtTen, 1, 0);
        grid.add(new Label("Giá thuê:"), 0, 1); grid.add(txtGia, 1, 1);
        grid.add(new Label("Diện tích:"), 0, 2); grid.add(txtDienTich, 1, 2);
        grid.add(new Label("Tầng:"), 0, 3); grid.add(txtTang, 1, 3);
        grid.add(new Label("Trạng thái:"), 0, 4); grid.add(cbTrangThai, 1, 4);

        dialog.getDialogPane().setContent(grid);
        
        ButtonType btnLuu = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnLuu, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnLuu) {
                try {
                    Phong p = isEdit ? phong : new Phong();
                    p.setTenPhong(txtTen.getText());
                    p.setGiaThue(Double.parseDouble(txtGia.getText()));
                    p.setDienTich(Double.parseDouble(txtDienTich.getText()));
                    p.setTang(txtTang.getText());
                    p.setTrangThai(cbTrangThai.getValue());
                    p.setSoNguoiToiDa(4); // Default
                    return p;
                } catch (NumberFormatException e) {
                    Alert err = new Alert(Alert.AlertType.ERROR, "Vui lòng nhập đúng định dạng số cho Giá thuê và Diện tích.");
                    err.showAndWait();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            boolean success = isEdit ? phongService.updatePhong(p) : phongService.addPhong(p);
            if (success) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Có lỗi xảy ra khi lưu phòng!").showAndWait();
            }
        });
    }
}

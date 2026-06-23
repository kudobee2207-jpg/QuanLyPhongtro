package com.quanlyphongtro.controller;

import com.quanlyphongtro.model.KhachThue;
import com.quanlyphongtro.model.Phong;
import com.quanlyphongtro.service.KhachThueService;
import com.quanlyphongtro.service.PhongService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.Optional;

public class KhachThueController {

    private final KhachThueService khachThueService = new KhachThueService();
    private final PhongService phongService = new PhongService();
    private ObservableList<KhachThue> masterData = FXCollections.observableArrayList();
    private ObservableList<KhachThue> filteredData = FXCollections.observableArrayList();

    private VBox root;
    private TableView<KhachThue> tableView;
    private TextField searchField;

    public KhachThueController() {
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
        Label title = new Label("Quản lý khách thuê");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Danh sách khách đang thuê và lịch sử thuê phòng");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        titleArea.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button("+ Thêm khách thuê");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> showAddEditDialog(null));

        header.getChildren().addAll(titleArea, spacer, btnAdd);

        // Filter Bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("Tìm theo tên, SĐT, CCCD...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, oldV, newV) -> filterData());

        Button btnRefresh = new Button("Tải lại");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> loadData());

        filterBar.getChildren().addAll(searchField, btnRefresh);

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

        TableColumn<KhachThue, String> colTen = new TableColumn<>("Họ Tên");
        colTen.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHoTen()));
        
        TableColumn<KhachThue, String> colSDT = new TableColumn<>("SĐT");
        colSDT.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSoDienThoai()));

        TableColumn<KhachThue, String> colCMND = new TableColumn<>("CCCD/CMND");
        colCMND.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSoCMND()));

        TableColumn<KhachThue, String> colPhong = new TableColumn<>("Phòng");
        colPhong.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTenPhong() != null ? data.getValue().getTenPhong() : "—"));

        TableColumn<KhachThue, String> colNgayVao = new TableColumn<>("Ngày Vào Ở");
        colNgayVao.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNgayVaoO() != null ? data.getValue().getNgayVaoO().toString() : "—"));

        TableColumn<KhachThue, String> colTrangThai = new TableColumn<>("Trạng Thái");
        colTrangThai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrangThai()));
        colTrangThai.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    if ("Đang thuê".equals(item)) {
                        badge.getStyleClass().add("badge-success");
                    } else {
                        badge.getStyleClass().add("badge-warning");
                    }
                    setGraphic(badge);
                }
            }
        });

        // Cột Thao tác
        TableColumn<KhachThue, Void> colAction = new TableColumn<>("Thao tác");
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnTraPhong = new Button("Trả phòng");
            private final HBox pane = new HBox(8, btnTraPhong);

            {
                btnTraPhong.getStyleClass().add("btn-danger");
                btnTraPhong.setStyle("-fx-padding: 4 8; -fx-font-size: 11px;");

                btnTraPhong.setOnAction(e -> {
                    KhachThue k = getTableView().getItems().get(getIndex());
                    traPhong(k);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    KhachThue k = getTableView().getItems().get(getIndex());
                    btnTraPhong.setVisible("Đang thuê".equals(k.getTrangThai()));
                    setGraphic(pane);
                }
            }
        });
        colAction.setPrefWidth(120);
        colAction.setSortable(false);

        tableView.getColumns().addAll(colTen, colSDT, colCMND, colPhong, colNgayVao, colTrangThai, colAction);
        tableView.setItems(filteredData);
    }

    private void loadData() {
        masterData.setAll(khachThueService.getAllKhachThue());
        filterData();
    }

    private void filterData() {
        String searchText = searchField.getText().toLowerCase();
        filteredData.clear();
        for (KhachThue k : masterData) {
            if (searchText.isEmpty() ||
                k.getHoTen().toLowerCase().contains(searchText) ||
                (k.getSoDienThoai() != null && k.getSoDienThoai().contains(searchText)) ||
                (k.getSoCMND() != null && k.getSoCMND().contains(searchText))) {
                filteredData.add(k);
            }
        }
    }

    private void traPhong(KhachThue k) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận trả phòng");
        alert.setHeaderText("Khách: " + k.getHoTen() + " - " + k.getTenPhong());
        alert.setContentText("Bạn có chắc chắn muốn kết thúc hợp đồng và cho khách này trả phòng? Phòng sẽ được cập nhật thành 'Trống'.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (khachThueService.traPhong(k.getId(), k.getPhongId())) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi cập nhật trả phòng.").showAndWait();
            }
        }
    }

    private void showAddEditDialog(KhachThue khach) {
        boolean isEdit = (khach != null);
        Dialog<KhachThue> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Sửa thông tin khách" : "Thêm khách thuê mới");
        dialog.setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField txtTen = new TextField(isEdit ? khach.getHoTen() : "");
        TextField txtSdt = new TextField(isEdit ? khach.getSoDienThoai() : "");
        TextField txtCmnd = new TextField(isEdit ? khach.getSoCMND() : "");
        TextField txtDiaChi = new TextField(isEdit ? khach.getDiaChiThuongTru() : "");
        DatePicker dpNgayVao = new DatePicker(isEdit ? khach.getNgayVaoO() : LocalDate.now());

        ComboBox<Phong> cbPhong = new ComboBox<>();
        // Load danh sách phòng trống
        ObservableList<Phong> phongTrongs = FXCollections.observableArrayList(phongService.getPhongTrong());
        cbPhong.setItems(phongTrongs);
        
        // Custom hiển thị ComboBox phòng
        cbPhong.setCellFactory(param -> new ListCell<Phong>() {
            @Override
            protected void updateItem(Phong item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getTenPhong() + " (" + item.getGiaThue() + "đ)");
            }
        });
        cbPhong.setButtonCell(new ListCell<Phong>() {
            @Override
            protected void updateItem(Phong item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("--- Chọn phòng ---");
                else setText(item.getTenPhong());
            }
        });

        grid.add(new Label("Họ tên:"), 0, 0); grid.add(txtTen, 1, 0);
        grid.add(new Label("SĐT:"), 0, 1); grid.add(txtSdt, 1, 1);
        grid.add(new Label("CCCD/CMND:"), 0, 2); grid.add(txtCmnd, 1, 2);
        grid.add(new Label("Quê quán:"), 0, 3); grid.add(txtDiaChi, 1, 3);
        grid.add(new Label("Phòng:"), 0, 4); grid.add(cbPhong, 1, 4);
        grid.add(new Label("Ngày vào ở:"), 0, 5); grid.add(dpNgayVao, 1, 5);

        if (isEdit) {
            cbPhong.setDisable(true); // Tạm không cho đổi phòng khi sửa
        }

        dialog.getDialogPane().setContent(grid);
        ButtonType btnLuu = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnLuu, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnLuu) {
                if (txtTen.getText().trim().isEmpty() || (!isEdit && cbPhong.getValue() == null)) {
                    new Alert(Alert.AlertType.ERROR, "Vui lòng nhập tên và chọn phòng!").showAndWait();
                    return null;
                }
                KhachThue k = isEdit ? khach : new KhachThue();
                k.setHoTen(txtTen.getText());
                k.setSoDienThoai(txtSdt.getText());
                k.setSoCMND(txtCmnd.getText());
                k.setDiaChiThuongTru(txtDiaChi.getText());
                if (!isEdit) k.setPhongId(cbPhong.getValue().getId());
                k.setNgayVaoO(dpNgayVao.getValue());
                k.setTrangThai("Đang thuê");
                return k;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(k -> {
            boolean success = isEdit ? khachThueService.updateKhachThue(k) : khachThueService.addKhachThue(k);
            if (success) {
                loadData();
            } else {
                new Alert(Alert.AlertType.ERROR, "Có lỗi xảy ra khi lưu khách thuê!").showAndWait();
            }
        });
    }
}

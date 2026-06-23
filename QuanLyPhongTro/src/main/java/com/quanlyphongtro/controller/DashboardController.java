package com.quanlyphongtro.controller;

import com.quanlyphongtro.component.RoomCard;
import com.quanlyphongtro.component.StatCard;
import com.quanlyphongtro.model.DashboardStats;
import com.quanlyphongtro.model.Phong;
import com.quanlyphongtro.service.DashboardService;
import com.quanlyphongtro.util.CurrencyFormatter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    private final DashboardService service = new DashboardService();
    private DashboardStats stats;
    private List<Phong> danhSachPhong;

    // UI References
    private ScrollPane mainScrollPane;
    private FlowPane roomGrid;
    private StatCard[] statCards;

    // Filters
    private TextField searchField;
    private String currentFilter = "Tất cả";
    private int currentThang = LocalDate.now().getMonthValue();
    private int currentNam = LocalDate.now().getYear();

    public DashboardController() {
        loadData();
    }

    private void loadData() {
        stats = service.getDashboardStats(currentThang, currentNam);
        danhSachPhong = service.getAllPhong();
    }

    public ScrollPane getView() {
        if (mainScrollPane == null) {
            buildUI();
        }
        return mainScrollPane;
    }

    private void buildUI() {
        VBox mainContent = new VBox(0);
        mainContent.setStyle("-fx-background-color: #F8FAFC;");

        // 1. Header
        mainContent.getChildren().add(buildHeader());

        // Scrollable content
        VBox scrollContent = new VBox(20);
        scrollContent.setPadding(new Insets(0, 24, 30, 24));

        // 2. Stat Cards
        scrollContent.getChildren().add(buildStatCards());

        // 3. Row: Sơ đồ phòng
        VBox roomDiagram = buildRoomDiagram();
        scrollContent.getChildren().add(roomDiagram);

        mainContent.getChildren().add(scrollContent);

        mainScrollPane = new ScrollPane(mainContent);
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScrollPane.setStyle("-fx-background-color: #F8FAFC; -fx-background: #F8FAFC;");
    }

    // ==================== HEADER ====================
    private VBox buildHeader() {
        VBox header = new VBox(0);
        header.setStyle(
            "-fx-background-color: white;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);"
        );
        header.setPadding(new Insets(20, 24, 16, 24));

        // Row 1: Title + Controls
        HBox titleRow = new HBox(16);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleArea = new VBox(4);
        Label title = new Label("Tổng quan nhà trọ");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Theo dõi tình trạng phòng, doanh thu, công nợ và hóa đơn trong tháng");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        titleArea.getChildren().addAll(title, subtitle);
        HBox.setHgrow(titleArea, Priority.ALWAYS);

        // Bộ lọc tháng
        ComboBox<String> cbThang = new ComboBox<>();
        for (int i = 1; i <= 12; i++) cbThang.getItems().add("Tháng " + i);
        cbThang.setValue("Tháng " + currentThang);
        cbThang.setStyle("-fx-font-size: 12px; -fx-pref-width: 110;");
        cbThang.setOnAction(e -> {
            currentThang = cbThang.getSelectionModel().getSelectedIndex() + 1;
            refreshDashboard();
        });

        ComboBox<String> cbNam = new ComboBox<>();
        for (int y = 2023; y <= 2026; y++) cbNam.getItems().add("Năm " + y);
        cbNam.setValue("Năm " + currentNam);
        cbNam.setStyle("-fx-font-size: 12px; -fx-pref-width: 95;");
        cbNam.setOnAction(e -> {
            currentNam = Integer.parseInt(cbNam.getValue().replace("Năm ", ""));
            refreshDashboard();
        });

        // Nút làm mới
        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setStyle(
            "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-size: 12px;"
            + "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 7 14 7 14;"
        );
        btnRefresh.setOnAction(e -> refreshDashboard());
        btnRefresh.setOnMouseEntered(e -> btnRefresh.setStyle(
            "-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-size: 12px;"
            + "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 7 14 7 14;"));
        btnRefresh.setOnMouseExited(e -> btnRefresh.setStyle(
            "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-size: 12px;"
            + "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 7 14 7 14;"));

        // Bell + Avatar
        Button btnBell = new Button("Thông báo");
        btnBell.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 7 14; -fx-text-fill: #334155;");

        titleRow.getChildren().addAll(titleArea, cbThang, cbNam, btnRefresh, btnBell);

        header.getChildren().add(titleRow);
        return header;
    }

    // ==================== STAT CARDS ====================
    private GridPane buildStatCards() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPadding(new Insets(4, 0, 0, 0));

        // Tạo 8 cột đều nhau
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(col);
        }

        statCards = new StatCard[8];

        Object[][] cardData = {
            {"", "Tổng số phòng", String.valueOf(stats.getTongSoPhong()), "Tất cả phòng đang quản lý", "#2563EB", null},
            {"", "Đã cho thuê", String.valueOf(stats.getSoPhongDaThue()), "Phòng đang có khách thuê", "#22C55E", null},
            {"", "Phòng trống", String.valueOf(stats.getSoPhongTrong()), "Sẵn sàng cho thuê", "#06B6D4", null},
            {"", "Doanh thu tháng", CurrencyFormatter.formatShort(stats.getDoanhThuThang()),
                "Tổng thu nhập tháng " + currentThang, "#F59E0B",
                CurrencyFormatter.formatPercent(stats.getTyLeThayDoiDoanhThu()) + " so với tháng trước"},
            {"", "Công nợ", CurrencyFormatter.formatShort(stats.getTongConNo()), "Tổng số tiền chưa thu", "#EF4444", null},
            {"", "HĐ chưa TT", String.valueOf(stats.getSoHoaDonChuaThanhToan()), "Hóa đơn chờ thanh toán", "#8B5CF6", null},
            {"", "Yêu cầu sửa", String.valueOf(stats.getSoYeuCauSuaChua()), "Cần xử lý", "#F97316", null},
            {"", "HĐ sắp hết hạn", String.valueOf(stats.getSoHopDongSapHetHan()), "Trong 30 ngày tới", "#EC4899", null},
        };

        for (int i = 0; i < cardData.length; i++) {
            Object[] d = cardData[i];
            StatCard card = new StatCard(
                (String) d[0], (String) d[1], (String) d[2],
                (String) d[3], (String) d[4], (String) d[5]
            );
            card.getStyleClass().add("stat-card");
            statCards[i] = card;
            grid.add(card, i % 4, i / 4);
        }

        return grid;
    }

    // ==================== SƠ ĐỒ PHÒNG ====================
    private VBox buildRoomDiagram() {
        VBox card = createCard();

        // Header
        Label title = new Label("Sơ đồ phòng");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label count = new Label(danhSachPhong.size() + " phòng");
        count.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");

        HBox header = new HBox(8, title);
        header.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, count);

        // Search + Filter bar
        searchField = new TextField();
        searchField.setPromptText("Tìm phòng hoặc tên khách...");
        searchField.setStyle("-fx-font-size: 12px; -fx-background-radius: 8; -fx-padding: 7 12;"
            + "-fx-background-color: #F1F5F9; -fx-border-color: transparent;");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, old, val) -> filterRooms());

        HBox filterRow = new HBox(8);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.getChildren().add(searchField);

        String[] filters = {"Tất cả", "Trống", "Đã thuê", "Đặt cọc", "Nợ tiền", "Đang sửa"};
        for (String f : filters) {
            Button btn = createFilterButton(f);
            filterRow.getChildren().add(btn);
        }

        // Chú thích màu
        HBox legend = new HBox(16);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(4, 0, 4, 0));
        String[][] legendData = {
            {"#22C55E", "Trống"}, {"#3B82F6", "Đã thuê"},
            {"#F59E0B", "Đặt cọc"}, {"#EF4444", "Nợ tiền"}, {"#94A3B8", "Đang sửa"}
        };
        for (String[] ld : legendData) {
            Circle dot = new Circle(5);
            dot.setFill(Color.web(ld[0]));
            Label lbl = new Label(ld[1]);
            lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            HBox item = new HBox(5, dot, lbl);
            item.setAlignment(Pos.CENTER_LEFT);
            legend.getChildren().add(item);
        }

        // Room grid
        roomGrid = new FlowPane();
        roomGrid.setHgap(12);
        roomGrid.setVgap(12);
        roomGrid.setPadding(new Insets(4, 0, 4, 0));
        buildRoomGrid(danhSachPhong);

        // Bọc trong ScrollPane
        ScrollPane roomScroll = new ScrollPane(roomGrid);
        roomScroll.setFitToWidth(true);
        roomScroll.setPrefHeight(340);
        roomScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        roomScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        card.getChildren().addAll(header, filterRow, legend, roomScroll);
        return card;
    }

    private Button createFilterButton(String label) {
        Button btn = new Button(label);
        boolean isActive = label.equals(currentFilter);
        btn.setStyle(isActive
            ? "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 11px; -fx-padding: 4 12; -fx-cursor: hand;"
            : "-fx-background-color: #F1F5F9; -fx-text-fill: #64748B; -fx-background-radius: 20; -fx-font-size: 11px; -fx-padding: 4 12; -fx-cursor: hand;"
        );
        btn.setOnAction(e -> {
            currentFilter = label;
            filterRooms();
            // Cập nhật style
            if (btn.getParent() instanceof HBox hbox) {
                for (Node n : hbox.getChildren()) {
                    if (n instanceof Button b && b.getText() != null) {
                        b.setStyle(b.getText().equals(currentFilter)
                            ? "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 11px; -fx-padding: 4 12; -fx-cursor: hand;"
                            : "-fx-background-color: #F1F5F9; -fx-text-fill: #64748B; -fx-background-radius: 20; -fx-font-size: 11px; -fx-padding: 4 12; -fx-cursor: hand;"
                        );
                    }
                }
            }
        });
        return btn;
    }

    private void buildRoomGrid(List<Phong> phongList) {
        roomGrid.getChildren().clear();
        if (phongList.isEmpty()) {
            Label noData = new Label("Không tìm thấy phòng nào phù hợp");
            noData.setStyle("-fx-font-size: 13px; -fx-text-fill: #94A3B8;");
            roomGrid.getChildren().add(noData);
            return;
        }
        for (Phong phong : phongList) {
            RoomCard card = new RoomCard(phong, this::showRoomDetail);
            roomGrid.getChildren().add(card);
        }
    }

    private void filterRooms() {
        String search = searchField.getText().toLowerCase().trim();
        List<Phong> filtered = danhSachPhong.stream().filter(p -> {
            boolean matchSearch = search.isEmpty()
                || p.getTenPhong().toLowerCase().contains(search)
                || (p.getTenKhachThue() != null && p.getTenKhachThue().toLowerCase().contains(search));
            
            boolean matchFilter = false;
            if (currentFilter.equals("Tất cả")) {
                matchFilter = true;
            } else if (currentFilter.equals("Nợ tiền")) {
                matchFilter = (p.getTrangThai() == Phong.TrangThai.NO_TIEN || p.getConNo() > 0);
            } else if (currentFilter.equals("Đã thuê")) {
                matchFilter = (p.getTrangThai() == Phong.TrangThai.DA_THUE || p.getTrangThai() == Phong.TrangThai.NO_TIEN || (p.getTenKhachThue() != null && !p.getTenKhachThue().isEmpty()));
            } else {
                matchFilter = p.getTrangThai().getTenHienThi().equals(currentFilter);
            }
            
            return matchSearch && matchFilter;
        }).collect(Collectors.toList());
        buildRoomGrid(filtered);
    }

    // ==================== POPUP CHI TIẾT PHÒNG ====================
    private void showRoomDetail(Phong phong) {
        // Tạo dialog popup chi tiết phòng
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Chi tiết phòng " + phong.getTenPhong());
        dialog.setHeaderText(null);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));
        content.setMinWidth(400);

        // Header
        String color = getPhongColor(phong.getTrangThai());
        HBox titleRow = new HBox(12);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleArea = new VBox(4);
        Label phongName = new Label(phong.getTenPhong());
        phongName.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label statusBadge = new Label(phong.getTrangThai().getTenHienThi());
        statusBadge.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 2 10; -fx-font-size: 12px;");
        titleArea.getChildren().addAll(phongName, statusBadge);
        titleRow.getChildren().addAll(titleArea);

        // Grid thông tin
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(16);
        infoGrid.setVgap(10);
        infoGrid.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; -fx-padding: 14;");

        addInfoRow(infoGrid, 0, "Giá thuê:", CurrencyFormatter.format(phong.getGiaThue()));
        addInfoRow(infoGrid, 1, "Tầng:", phong.getTang() != null ? String.valueOf(phong.getTang()) : "—");
        addInfoRow(infoGrid, 2, "Diện tích:", phong.getDienTich() > 0 ? phong.getDienTich() + " m²" : "—");
        addInfoRow(infoGrid, 3, "Khách thuê:", phong.getTenKhachThue() != null ? phong.getTenKhachThue() : "Chưa có");
        addInfoRow(infoGrid, 4, "Số người:", phong.getSoNguoiHienTai() + "/" + phong.getSoNguoiToiDa() + " người");

        if (phong.getConNo() > 0) {
            addInfoRow(infoGrid, 5, "Công nợ:", CurrencyFormatter.format(phong.getConNo()));
        }
        if (phong.getNgayHetHopDong() != null) {
            addInfoRow(infoGrid, 6, "Hết hạn HĐ:", phong.getNgayHetHopDong().toString());
        }

        content.getChildren().addAll(titleRow, infoGrid);

        // Action buttons
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button btnChinhSua = new Button("Chỉnh sửa");
        btnChinhSua.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;");
        Button btnDong = new Button("Đóng");
        btnDong.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #64748B; -fx-background-radius: 8; -fx-cursor: hand;");
        btnDong.setOnAction(e -> dialog.close());
        actions.getChildren().addAll(btnChinhSua, btnDong);
        content.getChildren().add(actions);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().lookupButton(ButtonType.CLOSE).setVisible(false);
        dialog.getDialogPane().setStyle("-fx-background-color: white;");
        dialog.showAndWait();
    }

    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label lblKey = new Label(label);
        lblKey.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B; -fx-font-weight: 600;");
        Label lblVal = new Label(value);
        lblVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #0F172A; -fx-font-weight: 500;");
        grid.add(lblKey, 0, row);
        grid.add(lblVal, 1, row);
    }

    private String getPhongColor(Phong.TrangThai trangThai) {
        return switch (trangThai) {
            case TRONG -> "#22C55E";
            case DA_THUE -> "#3B82F6";
            case DAT_COC -> "#F59E0B";
            case NO_TIEN -> "#EF4444";
            case DANG_SUA -> "#94A3B8";
        };
    }

    // ==================== REFRESH ====================
    private void refreshDashboard() {
        loadData();
        // Rebuild UI
        mainScrollPane = null;
        buildUI();
        if (mainScrollPane != null && mainScrollPane.getParent() instanceof StackPane stack) {
            stack.getChildren().setAll(mainScrollPane);
        }
    }

    // ==================== UTILITIES ====================
    private VBox createCard() {
        VBox card = new VBox(12);
        card.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 16;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        card.setPadding(new Insets(20));
        return card;
    }

    private void showNotification(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thông báo");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String hexToRgba(String hex, double opacity) {
        hex = hex.replace("#", "");
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        return String.format("rgba(%d,%d,%d,%.2f)", r, g, b, opacity);
    }
}

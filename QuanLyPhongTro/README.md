# 🏘️ Phần Mềm Quản Lý Phòng Trọ


## 🛠️ Cấu hình Database

Ứng dụng kết nối **SQL Server** với **Windows Authentication**.

> Database `QuanLyPhongTro` sẽ được **tự động tạo** khi khởi động lần đầu nếu chưa tồn tại!

Nếu cần thay đổi server, sửa trong [`DatabaseConnection.java`](src/main/java/com/quanlyphongtro/database/DatabaseConnection.java):
```java
private static final String SERVER_NAME = "localhost";  // Tên SQL Server
private static final String DB_NAME = "QuanLyPhongTro"; // Tên database
```

## 🏗️ Cấu Trúc Project

```
src/main/java/com/quanlyphongtro/
├── MainApp.java                  ← Entry point
├── controller/
│   ├── MainController.java       ← Navigation chính
│   └── DashboardController.java  ← Trang Tổng quan
├── model/
│   ├── Phong.java               ← Model phòng
│   ├── KhachThue.java           ← Model khách thuê
│   ├── HoaDon.java              ← Model hóa đơn
│   ├── HopDong.java             ← Model hợp đồng
│   └── DashboardStats.java      ← Thống kê dashboard
├── service/
│   └── DashboardService.java    ← Logic nghiệp vụ
├── database/
│   ├── DatabaseConnection.java  ← Kết nối SQL Server
│   └── DatabaseInitializer.java ← Tạo bảng + seed data
├── component/
│   ├── SidebarComponent.java    ← Sidebar navigation
│   ├── StatCard.java            ← Card thống kê
│   └── RoomCard.java            ← Card phòng
└── util/
    └── CurrencyFormatter.java   ← Format tiền VND

src/main/resources/
└── css/style.css                ← Toàn bộ CSS giao diện
```

## 📦 Tech Stack

| Thành phần | Version |
|---|---|
| Java | 25 (JDK) |
| JavaFX | 21.0.2 LTS |
| Maven | 3.9.11 (bundled IntelliJ) |
| Database | SQL Server (Windows Auth) |
| JDBC | mssql-jdbc 12.6.1 |

## 🎨 Tính Năng Dashboard

- ✅ **8 Stat Cards**: Tổng phòng, Đã thuê, Trống, Doanh thu, Công nợ, Hóa đơn, Sửa chữa, Hợp đồng
- ✅ **Sơ đồ phòng**: Grid cards với màu theo trạng thái
- ✅ **Tìm kiếm & Lọc**: Theo tên phòng, khách thuê, trạng thái
- ✅ **Click chi tiết**: Dialog popup khi click vào card phòng
- ✅ **Biểu đồ doanh thu**: BarChart 6 tháng gần nhất
- ✅ **Việc cần xử lý**: Cảnh báo hóa đơn quá hạn, hợp đồng sắp hết hạn
- ✅ **Hoạt động gần đây**: Timeline các hoạt động
- ✅ **Thao tác nhanh**: 7 nút thao tác nhanh
- ✅ **Bộ lọc tháng/năm**: Filter theo thời gian
- ✅ **Fallback data**: Chạy được ngay với dữ liệu mẫu khi chưa có DB

## 🗄️ Database Schema

| Bảng | Mô tả |
|---|---|
| `phong` | Thông tin phòng |
| `khach_thue` | Khách thuê |
| `hop_dong` | Hợp đồng |
| `hoa_don` | Hóa đơn tháng |
| `thanh_toan` | Thanh toán |
| `dien_nuoc` | Chỉ số điện nước |
| `sua_chua` | Yêu cầu sửa chữa |
| `thong_bao` | Thông báo |

## 🎨 Bảng Màu

| Màu | Hex | Dùng cho |
|---|---|---|
| Primary Blue | `#2563EB` | Nút chính, sidebar active |
| Background | `#F8FAFC` | Nền toàn trang |
| Sidebar | `#0F172A` | Sidebar dark |
| Success | `#22C55E` | Phòng trống |
| Warning | `#F59E0B` | Đặt cọc |
| Danger | `#EF4444` | Nợ tiền |
| Info | `#06B6D4` | Thông tin |

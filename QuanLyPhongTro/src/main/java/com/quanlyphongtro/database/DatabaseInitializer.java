package com.quanlyphongtro.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) return;

        System.out.println("[DB] Đang khởi tạo database...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            createTables(conn);
            seedSampleData(conn);
            initialized = true;
            System.out.println("[DB] Khởi tạo database thành công!");
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi khởi tạo database: " + e.getMessage());

        }
    }

    private static void createTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {

            // Xóa toàn bộ khóa ngoại cũ 
            stmt.execute("""
                WHILE(EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS WHERE CONSTRAINT_TYPE = 'FOREIGN KEY'))
                BEGIN
                    DECLARE @sql NVARCHAR(MAX) = (
                        SELECT TOP 1 'ALTER TABLE [' + TABLE_SCHEMA + '].[' + TABLE_NAME + '] DROP CONSTRAINT [' + CONSTRAINT_NAME + ']'
                        FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
                        WHERE CONSTRAINT_TYPE = 'FOREIGN KEY'
                    )
                    EXEC(@sql)
                END
            """);

            // Xóa toàn bộ các bảng cũ
            stmt.execute("""
                WHILE(EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE = 'BASE TABLE'))
                BEGIN
                    DECLARE @sql_table NVARCHAR(MAX) = (
                        SELECT TOP 1 'DROP TABLE [' + TABLE_SCHEMA + '].[' + TABLE_NAME + ']'
                        FROM INFORMATION_SCHEMA.TABLES
                        WHERE TABLE_TYPE = 'BASE TABLE'
                    )
                    EXEC(@sql_table)
                END
            """);

            // Bảng phòng
            stmt.execute("""
                CREATE TABLE phong (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    ten_phong NVARCHAR(50) NOT NULL,
                    mo_ta NVARCHAR(255),
                    gia_thue DECIMAL(18,2) NOT NULL,
                    dien_tich DECIMAL(10,2),
                    so_nguoi_toi_da INT DEFAULT 2,
                    trang_thai NVARCHAR(50) DEFAULT N'Trống',
                    tang INT DEFAULT 1,
                    khu_tro NVARCHAR(100)
                )
            """);

            // Bảng khách thuê
            stmt.execute("""
                CREATE TABLE khach_thue (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    phong_id INT,
                    ho_ten NVARCHAR(100) NOT NULL,
                    sdt NVARCHAR(20),
                    cccd NVARCHAR(20),
                    que_quan NVARCHAR(255),
                    ngay_bat_dau DATE,
                    ngay_ket_thuc DATE,
                    tien_coc DECIMAL(18,2) DEFAULT 0,
                    trang_thai NVARCHAR(50) DEFAULT N'Đang thuê',
                    FOREIGN KEY (phong_id) REFERENCES phong(id)
                )
            """);

            // Bảng hợp đồng
            stmt.execute("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='hop_dong' AND xtype='U')
                CREATE TABLE hop_dong (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    phong_id INT REFERENCES phong(id),
                    khach_thue_id INT REFERENCES khach_thue(id),
                    ngay_bat_dau DATE NOT NULL,
                    ngay_ket_thuc DATE NOT NULL,
                    tien_thue DECIMAL(18,0),
                    tien_coc DECIMAL(18,0),
                    trang_thai NVARCHAR(50) DEFAULT N'Còn hiệu lực',
                    dieu_khoan NVARCHAR(MAX),
                    ngay_ky DATE DEFAULT GETDATE()
                )
            """);

            // Bảng hóa đơn
            stmt.execute("""
                CREATE TABLE hoa_don (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    phong_id INT REFERENCES phong(id),
                    khach_thue_id INT REFERENCES khach_thue(id),
                    thang INT NOT NULL,
                    nam INT NOT NULL,
                    tien_phong DECIMAL(18,0) DEFAULT 0,
                    tien_dien DECIMAL(18,0) DEFAULT 0,
                    tien_nuoc DECIMAL(18,0) DEFAULT 0,
                    phi_dich_vu_khac DECIMAL(18,0) DEFAULT 0,
                    tong_tien DECIMAL(18,0) DEFAULT 0,
                    trang_thai NVARCHAR(50) DEFAULT N'Chưa thanh toán',
                    ngay_tao DATETIME DEFAULT GETDATE(),
                    ngay_han_thanh_toan DATE,
                    ngay_thanh_toan DATETIME,
                    ghi_chu NVARCHAR(500)
                )
            """);

            // Bảng thanh toán
            stmt.execute("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='thanh_toan' AND xtype='U')
                CREATE TABLE thanh_toan (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    hoa_don_id INT REFERENCES hoa_don(id),
                    so_tien DECIMAL(18,0) NOT NULL,
                    phuong_thuc NVARCHAR(50),
                    ngay_thanh_toan DATETIME DEFAULT GETDATE(),
                    ghi_chu NVARCHAR(300)
                )
            """);

            // Bảng điện nước
            stmt.execute("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='dien_nuoc' AND xtype='U')
                CREATE TABLE dien_nuoc (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    phong_id INT REFERENCES phong(id),
                    thang INT NOT NULL,
                    nam INT NOT NULL,
                    chi_so_dien_cu INT DEFAULT 0,
                    chi_so_dien_moi INT DEFAULT 0,
                    chi_so_nuoc_cu INT DEFAULT 0,
                    chi_so_nuoc_moi INT DEFAULT 0,
                    don_gia_dien DECIMAL(18,0) DEFAULT 3500,
                    don_gia_nuoc DECIMAL(18,0) DEFAULT 15000,
                    ngay_nhap DATETIME DEFAULT GETDATE()
                )
            """);

            // Bảng yêu cầu sửa chữa
            stmt.execute("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='sua_chua' AND xtype='U')
                CREATE TABLE sua_chua (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    phong_id INT REFERENCES phong(id),
                    tieu_de NVARCHAR(200) NOT NULL,
                    mo_ta NVARCHAR(1000),
                    do_uu_tien NVARCHAR(20) DEFAULT N'Trung bình',
                    trang_thai NVARCHAR(50) DEFAULT N'Chờ xử lý',
                    chi_phi DECIMAL(18,0) DEFAULT 0,
                    ngay_bao_cao DATETIME DEFAULT GETDATE(),
                    ngay_hoan_thanh DATETIME
                )
            """);

            // Bảng thông báo
            stmt.execute("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='thong_bao' AND xtype='U')
                CREATE TABLE thong_bao (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    tieu_de NVARCHAR(200) NOT NULL,
                    noi_dung NVARCHAR(1000),
                    loai NVARCHAR(50) DEFAULT N'Thông tin',
                    da_doc BIT DEFAULT 0,
                    ngay_tao DATETIME DEFAULT GETDATE()
                )
            """);

            System.out.println("[DB] Tất cả bảng đã được tạo.");
        }
    }

    private static void seedSampleData(Connection conn) throws SQLException {
        // Kiểm tra xem đã có dữ liệu chưa
        try (Statement checkStmt = conn.createStatement();
             ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) as cnt FROM phong")) {
            if (rs.next() && rs.getInt("cnt") > 0) {
                System.out.println("[DB] Đã có dữ liệu, bỏ qua seed data.");
                return;
            }
        }

        System.out.println("[DB] Đang tạo dữ liệu mẫu...");
        try (Statement stmt = conn.createStatement()) {

            // Thêm phòng mẫu (Sử dụng đúng nhãn từ enum TrangThai)
            stmt.execute("""
                INSERT INTO phong (ten_phong, mo_ta, gia_thue, dien_tich, so_nguoi_toi_da, trang_thai, tang, khu_tro) VALUES
                (N'P101', N'Phòng trọ có gác xép, cửa sổ thoáng', 2500000, 20, 3, N'Đã thuê', 1, N'Khu A'),
                (N'P102', N'Phòng trọ thường, ban công nhỏ', 2200000, 18, 2, N'Đã thuê', 1, N'Khu A'),
                (N'P103', N'Phòng rộng, phù hợp gia đình', 3500000, 30, 4, N'Trống', 1, N'Khu A'),
                (N'P201', N'Phòng có sẵn điều hòa, máy lạnh', 3000000, 22, 3, N'Đã thuê', 2, N'Khu B'),
                (N'P202', N'Phòng trọ tiêu chuẩn', 2800000, 15, 2, N'Đặt cọc', 2, N'Khu B'),
                (N'P203', N'Phòng trọ tiêu chuẩn, gần cầu thang', 1900000, 15, 2, N'Nợ tiền', 2, N'Khu B'),
                (N'P301', N'Phòng tầng thượng, siêu thoáng', 2800000, 25, 3, N'Trống', 3, N'Khu A'),
                (N'P302', N'Phòng trọ sinh viên', 1500000, 12, 1, N'Đang sửa', 3, N'Khu A')
            """);

            // Thêm khách thuê mẫu
            stmt.execute("""
                INSERT INTO khach_thue (phong_id, ho_ten, sdt, cccd, que_quan, ngay_bat_dau, tien_coc, trang_thai) VALUES
                (1, N'Nguyễn Văn An', '0912345678', '001092000123', N'Hà Nội', '2026-01-15', 2500000, N'Đang thuê'),
                (2, N'Trần Thị Bình', '0987654321', '034195000456', N'Thái Bình', '2026-02-01', 2200000, N'Đang thuê'),
                (4, N'Lê Văn Cường', '0901234567', '001090000789', N'Hà Nội', '2026-01-10', 3000000, N'Đang thuê'),
                (5, N'Phạm Thị Dung', '0934567890', '030198000111', N'Hải Dương', '2026-05-15', 2800000, N'Đang thuê'),
                (6, N'Hoàng Văn Em', '0978901234', '036199000222', N'Nam Định', '2026-01-05', 1900000, N'Đang thuê')
            """);

            // Thêm hợp đồng mẫu
            stmt.execute("""
                INSERT INTO hop_dong (phong_id, khach_thue_id, ngay_bat_dau, ngay_ket_thuc, tien_thue, tien_coc, trang_thai) VALUES
                (1, 1, '2026-01-15', '2027-01-15', 2500000, 2500000, N'Còn hiệu lực'),
                (2, 2, '2026-02-01', '2027-02-01', 2200000, 2200000, N'Còn hiệu lực'),
                (4, 3, '2026-01-10', '2027-01-10', 3000000, 3000000, N'Còn hiệu lực'),
                (5, 4, '2026-05-15', '2027-05-15', 2800000, 2800000, N'Còn hiệu lực'),
                (6, 5, '2026-01-05', '2027-01-05', 1900000, 1900000, N'Còn hiệu lực')
            """);

            // Thêm chỉ số điện nước từ tháng 1 đến tháng 6 năm 2026 (Chronological progression)
            stmt.execute("""
                INSERT INTO dien_nuoc (phong_id, thang, nam, chi_so_dien_cu, chi_so_dien_moi, chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_dien, don_gia_nuoc, ngay_nhap) VALUES
                -- Tháng 1/2026
                (1, 1, 2026, 100, 220, 10, 18, 3500, 15000, '2026-01-31'),
                (4, 1, 2026, 200, 330, 15, 23, 3500, 15000, '2026-01-31'),
                (6, 1, 2026, 80, 180, 8, 15, 3500, 15000, '2026-01-31'),
                -- Tháng 2/2026
                (1, 2, 2026, 220, 350, 18, 25, 3500, 15000, '2026-02-28'),
                (2, 2, 2026, 150, 260, 12, 19, 3500, 15000, '2026-02-28'),
                (4, 2, 2026, 330, 470, 23, 31, 3500, 15000, '2026-02-28'),
                (6, 2, 2026, 180, 290, 15, 22, 3500, 15000, '2026-02-28'),
                -- Tháng 3/2026
                (1, 3, 2026, 350, 490, 25, 33, 3500, 15000, '2026-03-31'),
                (2, 3, 2026, 260, 380, 19, 26, 3500, 15000, '2026-03-31'),
                (4, 3, 2026, 470, 620, 31, 39, 3500, 15000, '2026-03-31'),
                (6, 3, 2026, 290, 410, 22, 29, 3500, 15000, '2026-03-31'),
                -- Tháng 4/2026
                (1, 4, 2026, 490, 640, 33, 41, 3500, 15000, '2026-04-30'),
                (2, 4, 2026, 380, 510, 26, 34, 3500, 15000, '2026-04-30'),
                (4, 4, 2026, 620, 780, 39, 47, 3500, 15000, '2026-04-30'),
                (6, 4, 2026, 410, 540, 29, 36, 3500, 15000, '2026-04-30'),
                -- Tháng 5/2026
                (1, 5, 2026, 640, 800, 41, 49, 3500, 15000, '2026-05-31'),
                (2, 5, 2026, 510, 650, 34, 42, 3500, 15000, '2026-05-31'),
                (4, 5, 2026, 780, 950, 47, 55, 3500, 15000, '2026-05-31'),
                (5, 5, 2026, 50, 140, 5, 11, 3500, 15000, '2026-05-31'),
                (6, 5, 2026, 540, 680, 36, 43, 3500, 15000, '2026-05-31'),
                -- Tháng 6/2026 (Chỉ số ghi nhận cho tháng hiện tại)
                (1, 6, 2026, 800, 950, 49, 57, 3500, 15000, '2026-06-02'),
                (2, 6, 2026, 650, 800, 42, 50, 3500, 15000, '2026-06-02'),
                (4, 6, 2026, 950, 1120, 55, 64, 3500, 15000, '2026-06-02'),
                (5, 6, 2026, 140, 270, 11, 19, 3500, 15000, '2026-06-02'),
                (6, 6, 2026, 680, 810, 43, 51, 3500, 15000, '2026-06-02')
            """);

            // Thêm hóa đơn mẫu (Từ tháng 1 đến tháng 6 năm 2026)
            stmt.execute("""
                INSERT INTO hoa_don (phong_id, khach_thue_id, thang, nam, tien_phong, tien_dien, tien_nuoc, phi_dich_vu_khac, tong_tien, trang_thai, ngay_tao, ngay_han_thanh_toan, ngay_thanh_toan) VALUES
                -- Tháng 1/2026 (Đã thanh toán)
                (1, 1, 1, 2026, 2500000, 420000, 120000, 0, 3040000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-10'),
                (4, 3, 1, 2026, 3000000, 455000, 120000, 50000, 3625000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-09'),
                (6, 5, 1, 2026, 1900000, 350000, 105000, 0, 2355000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-12'),

                -- Tháng 2/2026 (Đã thanh toán)
                (1, 1, 2, 2026, 2500000, 455000, 105000, 0, 3060000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-10'),
                (2, 2, 2, 2026, 2200000, 385000, 105000, 0, 2690000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-12'),
                (4, 3, 2, 2026, 3000000, 490000, 120000, 50000, 3660000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-09'),
                (6, 5, 2, 2026, 1900000, 385000, 105000, 0, 2390000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-11'),

                -- Tháng 3/2026 (Đã thanh toán)
                (1, 1, 3, 2026, 2500000, 490000, 120000, 0, 3110000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-10'),
                (2, 2, 3, 2026, 2200000, 420000, 105000, 0, 2725000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-09'),
                (4, 3, 3, 2026, 3000000, 525000, 120000, 50000, 3695000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-11'),
                (6, 5, 3, 2026, 1900000, 420000, 105000, 0, 2425000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-12'),

                -- Tháng 4/2026 (Đã thanh toán)
                (1, 1, 4, 2026, 2500000, 525000, 120000, 0, 3145000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-10'),
                (2, 2, 4, 2026, 2200000, 455000, 120000, 0, 2775000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-08'),
                (4, 3, 4, 2026, 3000000, 560000, 120000, 50000, 3730000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-09'),
                (6, 5, 4, 2026, 1900000, 455000, 105000, 0, 2460000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-12'),

                -- Tháng 5/2026 (Đã thanh toán)
                (1, 1, 5, 2026, 2500000, 560000, 120000, 0, 3180000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-10'),
                (2, 2, 5, 2026, 2200000, 490000, 120000, 0, 2810000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-09'),
                (4, 3, 5, 2026, 3000000, 595000, 120000, 50000, 3765000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-11'),
                (5, 4, 5, 2026, 2800000, 315000, 90000, 0, 3205000, N'Đã thanh toán', '2026-05-16', '2026-05-25', '2026-05-20'),
                (6, 5, 5, 2026, 1900000, 490000, 105000, 0, 2495000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-12'),

                -- Tháng 6/2026 (Tháng hiện tại, một số thanh toán, một số chưa thanh toán để có nợ)
                (1, 1, 6, 2026, 2500000, 525000, 120000, 0, 3145000, N'Đã thanh toán', '2026-06-01', '2026-06-15', '2026-06-02'),
                (2, 2, 6, 2026, 2200000, 525000, 120000, 0, 2845000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL),
                (4, 3, 6, 2026, 3000000, 595000, 135000, 50000, 3780000, N'Đã thanh toán', '2026-06-01', '2026-06-15', '2026-06-02'),
                (5, 4, 6, 2026, 2800000, 455000, 120000, 0, 3375000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL),
                (6, 5, 6, 2026, 1900000, 455000, 120000, 0, 2475000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL)
            """);

            // Thêm yêu cầu sửa chữa
            stmt.execute("""
                INSERT INTO sua_chua (phong_id, tieu_de, mo_ta, do_uu_tien, trang_thai) VALUES
                (8, N'Rò rỉ nước tắm', N'Vòi nước bị rò rỉ cần sửa gấp', N'Cao', N'Đang xử lý'),
                (2, N'Quạt trần hỏng', N'Quạt trần không quay được', N'Trung bình', N'Chờ xử lý'),
                (4, N'Ổ điện bị hỏng', N'Một ổ điện gần cửa không dùng được', N'Cao', N'Chờ xử lý')
            """);

        }
    }
}

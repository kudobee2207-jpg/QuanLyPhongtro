
IF DB_ID(N'QuanLyPhongTro') IS NULL
BEGIN
    CREATE DATABASE [QuanLyPhongTro];
END
GO

USE [QuanLyPhongTro];
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;
GO

BEGIN TRANSACTION;

DROP TABLE IF EXISTS dbo.thong_bao;
DROP TABLE IF EXISTS dbo.sua_chua;
DROP TABLE IF EXISTS dbo.dien_nuoc;
DROP TABLE IF EXISTS dbo.thanh_toan;
DROP TABLE IF EXISTS dbo.hoa_don;
DROP TABLE IF EXISTS dbo.hop_dong;
DROP TABLE IF EXISTS dbo.khach_thue;
DROP TABLE IF EXISTS dbo.phong;

CREATE TABLE dbo.phong (
    id INT IDENTITY(1,1) NOT NULL,
    ten_phong NVARCHAR(50) NOT NULL,
    mo_ta NVARCHAR(255) NULL,
    gia_thue DECIMAL(18,2) NOT NULL,
    dien_tich DECIMAL(10,2) NULL,
    so_nguoi_toi_da INT NOT NULL CONSTRAINT DF_phong_so_nguoi_toi_da DEFAULT (2),
    trang_thai NVARCHAR(50) NOT NULL CONSTRAINT DF_phong_trang_thai DEFAULT (N'Trống'),
    tang NVARCHAR(50) NULL,
    khu_tro NVARCHAR(100) NULL,

    CONSTRAINT PK_phong PRIMARY KEY (id),
    CONSTRAINT UQ_phong_ten_phong UNIQUE (ten_phong),
    CONSTRAINT CK_phong_gia_thue CHECK (gia_thue >= 0),
    CONSTRAINT CK_phong_dien_tich CHECK (dien_tich IS NULL OR dien_tich >= 0),
    CONSTRAINT CK_phong_so_nguoi_toi_da CHECK (so_nguoi_toi_da > 0)
);

CREATE TABLE dbo.khach_thue (
    id INT IDENTITY(1,1) NOT NULL,
    phong_id INT NOT NULL,
    ho_ten NVARCHAR(100) NOT NULL,
    sdt NVARCHAR(20) NULL,
    so_dien_thoai AS (sdt),
    cccd NVARCHAR(20) NULL,
    que_quan NVARCHAR(255) NULL,
    ngay_bat_dau DATE NULL,
    ngay_ket_thuc DATE NULL,
    tien_coc DECIMAL(18,2) NOT NULL CONSTRAINT DF_khach_thue_tien_coc DEFAULT (0),
    trang_thai NVARCHAR(50) NOT NULL CONSTRAINT DF_khach_thue_trang_thai DEFAULT (N'Đang thuê'),

    CONSTRAINT PK_khach_thue PRIMARY KEY (id),
    CONSTRAINT FK_khach_thue_phong FOREIGN KEY (phong_id) REFERENCES dbo.phong(id),
    CONSTRAINT CK_khach_thue_tien_coc CHECK (tien_coc >= 0)
);

CREATE TABLE dbo.hop_dong (
    id INT IDENTITY(1,1) NOT NULL,
    phong_id INT NOT NULL,
    khach_thue_id INT NOT NULL,
    ngay_bat_dau DATE NOT NULL,
    ngay_ket_thuc DATE NOT NULL,
    tien_thue DECIMAL(18,0) NULL,
    tien_coc DECIMAL(18,0) NULL,
    trang_thai NVARCHAR(50) NOT NULL CONSTRAINT DF_hop_dong_trang_thai DEFAULT (N'Còn hiệu lực'),
    dieu_khoan NVARCHAR(MAX) NULL,
    ngay_ky DATE NOT NULL CONSTRAINT DF_hop_dong_ngay_ky DEFAULT (CONVERT(date, GETDATE())),

    CONSTRAINT PK_hop_dong PRIMARY KEY (id),
    CONSTRAINT FK_hop_dong_phong FOREIGN KEY (phong_id) REFERENCES dbo.phong(id),
    CONSTRAINT FK_hop_dong_khach_thue FOREIGN KEY (khach_thue_id) REFERENCES dbo.khach_thue(id),
    CONSTRAINT CK_hop_dong_ngay CHECK (ngay_ket_thuc >= ngay_bat_dau),
    CONSTRAINT CK_hop_dong_tien_thue CHECK (tien_thue IS NULL OR tien_thue >= 0),
    CONSTRAINT CK_hop_dong_tien_coc CHECK (tien_coc IS NULL OR tien_coc >= 0)
);

CREATE TABLE dbo.hoa_don (
    id INT IDENTITY(1,1) NOT NULL,
    phong_id INT NOT NULL,
    khach_thue_id INT NOT NULL,
    thang INT NOT NULL,
    nam INT NOT NULL,
    tien_phong DECIMAL(18,0) NOT NULL CONSTRAINT DF_hoa_don_tien_phong DEFAULT (0),
    tien_dien DECIMAL(18,0) NOT NULL CONSTRAINT DF_hoa_don_tien_dien DEFAULT (0),
    tien_nuoc DECIMAL(18,0) NOT NULL CONSTRAINT DF_hoa_don_tien_nuoc DEFAULT (0),
    phi_dich_vu_khac DECIMAL(18,0) NOT NULL CONSTRAINT DF_hoa_don_phi_dich_vu_khac DEFAULT (0),
    tong_tien DECIMAL(18,0) NOT NULL CONSTRAINT DF_hoa_don_tong_tien DEFAULT (0),
    trang_thai NVARCHAR(50) NOT NULL CONSTRAINT DF_hoa_don_trang_thai DEFAULT (N'Chưa thanh toán'),
    ngay_tao DATETIME NOT NULL CONSTRAINT DF_hoa_don_ngay_tao DEFAULT (GETDATE()),
    ngay_han_thanh_toan DATE NULL,
    ngay_thanh_toan DATETIME NULL,
    ghi_chu NVARCHAR(500) NULL,

    CONSTRAINT PK_hoa_don PRIMARY KEY (id),
    CONSTRAINT FK_hoa_don_phong FOREIGN KEY (phong_id) REFERENCES dbo.phong(id),
    CONSTRAINT FK_hoa_don_khach_thue FOREIGN KEY (khach_thue_id) REFERENCES dbo.khach_thue(id),
    CONSTRAINT CK_hoa_don_thang CHECK (thang BETWEEN 1 AND 12),
    CONSTRAINT CK_hoa_don_nam CHECK (nam BETWEEN 2000 AND 2100),
    CONSTRAINT CK_hoa_don_tien CHECK (
        tien_phong >= 0
        AND tien_dien >= 0
        AND tien_nuoc >= 0
        AND phi_dich_vu_khac >= 0
        AND tong_tien >= 0
    )
);

CREATE TABLE dbo.thanh_toan (
    id INT IDENTITY(1,1) NOT NULL,
    hoa_don_id INT NOT NULL,
    so_tien DECIMAL(18,0) NOT NULL,
    phuong_thuc NVARCHAR(50) NULL,
    ngay_thanh_toan DATETIME NOT NULL CONSTRAINT DF_thanh_toan_ngay DEFAULT (GETDATE()),
    ghi_chu NVARCHAR(300) NULL,

    CONSTRAINT PK_thanh_toan PRIMARY KEY (id),
    CONSTRAINT FK_thanh_toan_hoa_don FOREIGN KEY (hoa_don_id) REFERENCES dbo.hoa_don(id),
    CONSTRAINT CK_thanh_toan_so_tien CHECK (so_tien >= 0)
);

CREATE TABLE dbo.dien_nuoc (
    id INT IDENTITY(1,1) NOT NULL,
    phong_id INT NOT NULL,
    thang INT NOT NULL,
    nam INT NOT NULL,
    chi_so_dien_cu INT NOT NULL CONSTRAINT DF_dien_nuoc_dien_cu DEFAULT (0),
    chi_so_dien_moi INT NOT NULL CONSTRAINT DF_dien_nuoc_dien_moi DEFAULT (0),
    chi_so_nuoc_cu INT NOT NULL CONSTRAINT DF_dien_nuoc_nuoc_cu DEFAULT (0),
    chi_so_nuoc_moi INT NOT NULL CONSTRAINT DF_dien_nuoc_nuoc_moi DEFAULT (0),
    don_gia_dien DECIMAL(18,0) NOT NULL CONSTRAINT DF_dien_nuoc_don_gia_dien DEFAULT (3500),
    don_gia_nuoc DECIMAL(18,0) NOT NULL CONSTRAINT DF_dien_nuoc_don_gia_nuoc DEFAULT (15000),
    ngay_nhap DATETIME NOT NULL CONSTRAINT DF_dien_nuoc_ngay_nhap DEFAULT (GETDATE()),

    CONSTRAINT PK_dien_nuoc PRIMARY KEY (id),
    CONSTRAINT FK_dien_nuoc_phong FOREIGN KEY (phong_id) REFERENCES dbo.phong(id),
    CONSTRAINT CK_dien_nuoc_thang CHECK (thang BETWEEN 1 AND 12),
    CONSTRAINT CK_dien_nuoc_nam CHECK (nam BETWEEN 2000 AND 2100),
    CONSTRAINT CK_dien_nuoc_chi_so CHECK (
        chi_so_dien_cu >= 0
        AND chi_so_dien_moi >= chi_so_dien_cu
        AND chi_so_nuoc_cu >= 0
        AND chi_so_nuoc_moi >= chi_so_nuoc_cu
    ),
    CONSTRAINT CK_dien_nuoc_don_gia CHECK (don_gia_dien >= 0 AND don_gia_nuoc >= 0)
);

CREATE TABLE dbo.sua_chua (
    id INT IDENTITY(1,1) NOT NULL,
    phong_id INT NOT NULL,
    tieu_de NVARCHAR(200) NOT NULL,
    mo_ta NVARCHAR(1000) NULL,
    do_uu_tien NVARCHAR(20) NOT NULL CONSTRAINT DF_sua_chua_do_uu_tien DEFAULT (N'Trung bình'),
    trang_thai NVARCHAR(50) NOT NULL CONSTRAINT DF_sua_chua_trang_thai DEFAULT (N'Chờ xử lý'),
    chi_phi DECIMAL(18,0) NOT NULL CONSTRAINT DF_sua_chua_chi_phi DEFAULT (0),
    ngay_bao_cao DATETIME NOT NULL CONSTRAINT DF_sua_chua_ngay_bao_cao DEFAULT (GETDATE()),
    ngay_hoan_thanh DATETIME NULL,

    CONSTRAINT PK_sua_chua PRIMARY KEY (id),
    CONSTRAINT FK_sua_chua_phong FOREIGN KEY (phong_id) REFERENCES dbo.phong(id),
    CONSTRAINT CK_sua_chua_chi_phi CHECK (chi_phi >= 0)
);

CREATE TABLE dbo.thong_bao (
    id INT IDENTITY(1,1) NOT NULL,
    tieu_de NVARCHAR(200) NOT NULL,
    noi_dung NVARCHAR(1000) NULL,
    loai NVARCHAR(50) NOT NULL CONSTRAINT DF_thong_bao_loai DEFAULT (N'Thông tin'),
    da_doc BIT NOT NULL CONSTRAINT DF_thong_bao_da_doc DEFAULT (0),
    ngay_tao DATETIME NOT NULL CONSTRAINT DF_thong_bao_ngay_tao DEFAULT (GETDATE()),

    CONSTRAINT PK_thong_bao PRIMARY KEY (id)
);

CREATE INDEX IX_khach_thue_phong_trang_thai
    ON dbo.khach_thue(phong_id, trang_thai)
    INCLUDE (ho_ten, sdt);

CREATE INDEX IX_hop_dong_phong_trang_thai
    ON dbo.hop_dong(phong_id, trang_thai, ngay_ket_thuc);

CREATE UNIQUE INDEX UX_hoa_don_phong_thang_nam
    ON dbo.hoa_don(phong_id, thang, nam);

CREATE INDEX IX_hoa_don_thang_nam_trang_thai
    ON dbo.hoa_don(thang, nam, trang_thai)
    INCLUDE (tong_tien, ngay_tao);

CREATE UNIQUE INDEX UX_dien_nuoc_phong_thang_nam
    ON dbo.dien_nuoc(phong_id, thang, nam);

CREATE INDEX IX_sua_chua_trang_thai
    ON dbo.sua_chua(trang_thai);

INSERT INTO dbo.phong
    (ten_phong, mo_ta, gia_thue, dien_tich, so_nguoi_toi_da, trang_thai, tang, khu_tro)
VALUES
    (N'P101', N'Phòng trọ có gác xép, cửa sổ thoáng', 2500000, 20, 3, N'Đã thuê', N'Tầng 1', N'Khu A'),
    (N'P102', N'Phòng trọ thường, ban công nhỏ', 2200000, 18, 2, N'Đã thuê', N'Tầng 1', N'Khu A'),
    (N'P103', N'Phòng rộng, phù hợp gia đình', 3500000, 30, 4, N'Trống', N'Tầng 1', N'Khu A'),
    (N'P201', N'Phòng có sẵn điều hòa, máy lạnh', 3000000, 22, 3, N'Đã thuê', N'Tầng 2', N'Khu B'),
    (N'P202', N'Phòng trọ tiêu chuẩn', 2800000, 15, 2, N'Đặt cọc', N'Tầng 2', N'Khu B'),
    (N'P203', N'Phòng trọ tiêu chuẩn, gần cầu thang', 1900000, 15, 2, N'Nợ tiền', N'Tầng 2', N'Khu B'),
    (N'P301', N'Phòng tầng thượng, siêu thoáng', 2800000, 25, 3, N'Trống', N'Tầng 3', N'Khu A'),
    (N'P302', N'Phòng trọ sinh viên', 1500000, 12, 1, N'Đang sửa', N'Tầng 3', N'Khu A');

INSERT INTO dbo.khach_thue
    (phong_id, ho_ten, sdt, cccd, que_quan, ngay_bat_dau, tien_coc, trang_thai)
VALUES
    (1, N'Nguyễn Văn An', N'0912345678', N'001092000123', N'Hà Nội', '2026-01-15', 2500000, N'Đang thuê'),
    (2, N'Trần Thị Bình', N'0987654321', N'034195000456', N'Thái Bình', '2026-02-01', 2200000, N'Đang thuê'),
    (4, N'Lê Văn Cường', N'0901234567', N'001090000789', N'Hà Nội', '2026-01-10', 3000000, N'Đang thuê'),
    (5, N'Phạm Thị Dung', N'0934567890', N'030198000111', N'Hải Dương', '2026-05-15', 2800000, N'Đang thuê'),
    (6, N'Hoàng Văn Em', N'0978901234', N'036199000222', N'Nam Định', '2026-01-05', 1900000, N'Đang thuê');

INSERT INTO dbo.hop_dong
    (phong_id, khach_thue_id, ngay_bat_dau, ngay_ket_thuc, tien_thue, tien_coc, trang_thai)
VALUES
    (1, 1, '2026-01-15', '2027-01-15', 2500000, 2500000, N'Còn hiệu lực'),
    (2, 2, '2026-02-01', '2027-02-01', 2200000, 2200000, N'Còn hiệu lực'),
    (4, 3, '2026-01-10', '2027-01-10', 3000000, 3000000, N'Còn hiệu lực'),
    (5, 4, '2026-05-15', '2027-05-15', 2800000, 2800000, N'Còn hiệu lực'),
    (6, 5, '2026-01-05', '2027-01-05', 1900000, 1900000, N'Còn hiệu lực');

INSERT INTO dbo.dien_nuoc
    (phong_id, thang, nam, chi_so_dien_cu, chi_so_dien_moi, chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_dien, don_gia_nuoc, ngay_nhap)
VALUES
    (1, 1, 2026, 100, 220, 10, 18, 3500, 15000, '2026-01-31'),
    (4, 1, 2026, 200, 330, 15, 23, 3500, 15000, '2026-01-31'),
    (6, 1, 2026, 80, 180, 8, 15, 3500, 15000, '2026-01-31'),

    (1, 2, 2026, 220, 350, 18, 25, 3500, 15000, '2026-02-28'),
    (2, 2, 2026, 150, 260, 12, 19, 3500, 15000, '2026-02-28'),
    (4, 2, 2026, 330, 470, 23, 31, 3500, 15000, '2026-02-28'),
    (6, 2, 2026, 180, 290, 15, 22, 3500, 15000, '2026-02-28'),

    (1, 3, 2026, 350, 490, 25, 33, 3500, 15000, '2026-03-31'),
    (2, 3, 2026, 260, 380, 19, 26, 3500, 15000, '2026-03-31'),
    (4, 3, 2026, 470, 620, 31, 39, 3500, 15000, '2026-03-31'),
    (6, 3, 2026, 290, 410, 22, 29, 3500, 15000, '2026-03-31'),

    (1, 4, 2026, 490, 640, 33, 41, 3500, 15000, '2026-04-30'),
    (2, 4, 2026, 380, 510, 26, 34, 3500, 15000, '2026-04-30'),
    (4, 4, 2026, 620, 780, 39, 47, 3500, 15000, '2026-04-30'),
    (6, 4, 2026, 410, 540, 29, 36, 3500, 15000, '2026-04-30'),

    (1, 5, 2026, 640, 800, 41, 49, 3500, 15000, '2026-05-31'),
    (2, 5, 2026, 510, 650, 34, 42, 3500, 15000, '2026-05-31'),
    (4, 5, 2026, 780, 950, 47, 55, 3500, 15000, '2026-05-31'),
    (5, 5, 2026, 50, 140, 5, 11, 3500, 15000, '2026-05-31'),
    (6, 5, 2026, 540, 680, 36, 43, 3500, 15000, '2026-05-31'),

    (1, 6, 2026, 800, 950, 49, 57, 3500, 15000, '2026-06-02'),
    (2, 6, 2026, 650, 800, 42, 50, 3500, 15000, '2026-06-02'),
    (4, 6, 2026, 950, 1120, 55, 64, 3500, 15000, '2026-06-02'),
    (5, 6, 2026, 140, 270, 11, 19, 3500, 15000, '2026-06-02'),
    (6, 6, 2026, 680, 810, 43, 51, 3500, 15000, '2026-06-02');

INSERT INTO dbo.hoa_don
    (phong_id, khach_thue_id, thang, nam, tien_phong, tien_dien, tien_nuoc, phi_dich_vu_khac, tong_tien, trang_thai, ngay_tao, ngay_han_thanh_toan, ngay_thanh_toan)
VALUES
    (1, 1, 1, 2026, 2500000, 420000, 120000, 0, 3040000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-10'),
    (4, 3, 1, 2026, 3000000, 455000, 120000, 50000, 3625000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-09'),
    (6, 5, 1, 2026, 1900000, 350000, 105000, 0, 2355000, N'Đã thanh toán', '2026-01-05', '2026-01-15', '2026-01-12'),

    (1, 1, 2, 2026, 2500000, 455000, 105000, 0, 3060000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-10'),
    (2, 2, 2, 2026, 2200000, 385000, 105000, 0, 2690000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-12'),
    (4, 3, 2, 2026, 3000000, 490000, 120000, 50000, 3660000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-09'),
    (6, 5, 2, 2026, 1900000, 385000, 105000, 0, 2390000, N'Đã thanh toán', '2026-02-05', '2026-02-15', '2026-02-11'),

    (1, 1, 3, 2026, 2500000, 490000, 120000, 0, 3110000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-10'),
    (2, 2, 3, 2026, 2200000, 420000, 105000, 0, 2725000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-09'),
    (4, 3, 3, 2026, 3000000, 525000, 120000, 50000, 3695000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-11'),
    (6, 5, 3, 2026, 1900000, 420000, 105000, 0, 2425000, N'Đã thanh toán', '2026-03-05', '2026-03-15', '2026-03-12'),

    (1, 1, 4, 2026, 2500000, 525000, 120000, 0, 3145000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-10'),
    (2, 2, 4, 2026, 2200000, 455000, 120000, 0, 2775000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-08'),
    (4, 3, 4, 2026, 3000000, 560000, 120000, 50000, 3730000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-09'),
    (6, 5, 4, 2026, 1900000, 455000, 105000, 0, 2460000, N'Đã thanh toán', '2026-04-05', '2026-04-15', '2026-04-12'),

    (1, 1, 5, 2026, 2500000, 560000, 120000, 0, 3180000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-10'),
    (2, 2, 5, 2026, 2200000, 490000, 120000, 0, 2810000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-09'),
    (4, 3, 5, 2026, 3000000, 595000, 120000, 50000, 3765000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-11'),
    (5, 4, 5, 2026, 2800000, 315000, 90000, 0, 3205000, N'Đã thanh toán', '2026-05-16', '2026-05-25', '2026-05-20'),
    (6, 5, 5, 2026, 1900000, 490000, 105000, 0, 2495000, N'Đã thanh toán', '2026-05-05', '2026-05-15', '2026-05-12'),

    (1, 1, 6, 2026, 2500000, 525000, 120000, 0, 3145000, N'Đã thanh toán', '2026-06-01', '2026-06-15', '2026-06-02'),
    (2, 2, 6, 2026, 2200000, 525000, 120000, 0, 2845000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL),
    (4, 3, 6, 2026, 3000000, 595000, 135000, 50000, 3780000, N'Đã thanh toán', '2026-06-01', '2026-06-15', '2026-06-02'),
    (5, 4, 6, 2026, 2800000, 455000, 120000, 0, 3375000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL),
    (6, 5, 6, 2026, 1900000, 455000, 120000, 0, 2475000, N'Chưa thanh toán', '2026-06-01', '2026-06-15', NULL);

INSERT INTO dbo.sua_chua
    (phong_id, tieu_de, mo_ta, do_uu_tien, trang_thai)
VALUES
    (8, N'Rò rỉ nước tắm', N'Vòi nước bị rò rỉ cần sửa gấp', N'Cao', N'Đang xử lý'),
    (2, N'Quạt trần hỏng', N'Quạt trần không quay được', N'Trung bình', N'Chờ xử lý'),
    (4, N'Ổ điện bị hỏng', N'Một ổ điện gần cửa không dùng được', N'Cao', N'Chờ xử lý');

INSERT INTO dbo.thong_bao
    (tieu_de, noi_dung, loai, da_doc, ngay_tao)
VALUES
    (N'Hóa đơn tháng 6', N'Đã tạo dữ liệu hóa đơn mẫu tháng 6/2026.', N'Hóa đơn', 0, '2026-06-01'),
    (N'Nhắc nhập điện nước', N'Kiểm tra chỉ số điện nước trước khi lập hóa đơn.', N'Nhắc việc', 0, '2026-06-02');

COMMIT TRANSACTION;
GO

PRINT N'Đã setup xong database QuanLyPhongTro.';
GO

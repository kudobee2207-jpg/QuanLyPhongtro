package com.quanlyphongtro.model;

import java.time.LocalDate;

public class Phong {
    public enum TrangThai {
        TRONG("Trống"),
        DA_THUE("Đã thuê"),
        DAT_COC("Đặt cọc"),
        NO_TIEN("Nợ tiền"),
        DANG_SUA("Đang sửa");

        private final String tenHienThi;
        TrangThai(String tenHienThi) { this.tenHienThi = tenHienThi; }
        public String getTenHienThi() { return tenHienThi; }

        public static TrangThai fromString(String s) {
            for (TrangThai t : values()) {
                if (t.tenHienThi.equalsIgnoreCase(s) || t.name().equalsIgnoreCase(s)) return t;
            }
            return TRONG;
        }
    }

    private int id;
    private String tenPhong;
    private String moTa;
    private double giaThue;
    private double dienTich;
    private int soNguoiToiDa;
    private TrangThai trangThai;
    private String tang;
    private String khuTro;

    // Thông tin khách (join từ KhachThue)
    private String tenKhachThue;
    private int soNguoiHienTai;
    private double conNo;
    private LocalDate ngayHetHopDong;
    private String trangThaiThanhToan;

    public Phong() {}

    public Phong(int id, String tenPhong, double giaThue, TrangThai trangThai) {
        this.id = id;
        this.tenPhong = tenPhong;
        this.giaThue = giaThue;
        this.trangThai = trangThai;
    }

    //GETTERS & SETTERS
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public double getGiaThue() { return giaThue; }
    public void setGiaThue(double giaThue) { this.giaThue = giaThue; }

    public double getDienTich() { return dienTich; }
    public void setDienTich(double dienTich) { this.dienTich = dienTich; }

    public int getSoNguoiToiDa() { return soNguoiToiDa; }
    public void setSoNguoiToiDa(int soNguoiToiDa) { this.soNguoiToiDa = soNguoiToiDa; }

    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }

    public String getTang() { return tang; }
    public void setTang(String tang) { this.tang = tang; }

    public String getKhuTro() { return khuTro; }
    public void setKhuTro(String khuTro) { this.khuTro = khuTro; }

    public String getTenKhachThue() { return tenKhachThue; }
    public void setTenKhachThue(String tenKhachThue) { this.tenKhachThue = tenKhachThue; }

    public int getSoNguoiHienTai() { return soNguoiHienTai; }
    public void setSoNguoiHienTai(int soNguoiHienTai) { this.soNguoiHienTai = soNguoiHienTai; }

    public double getConNo() { return conNo; }
    public void setConNo(double conNo) { this.conNo = conNo; }

    public LocalDate getNgayHetHopDong() { return ngayHetHopDong; }
    public void setNgayHetHopDong(LocalDate ngayHetHopDong) { this.ngayHetHopDong = ngayHetHopDong; }

    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }

    @Override
    public String toString() {
        return "Phong{id=" + id + ", tenPhong='" + tenPhong + "', trangThai=" + trangThai + "}";
    }
}

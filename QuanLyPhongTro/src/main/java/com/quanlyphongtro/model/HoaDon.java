package com.quanlyphongtro.model;

import java.time.LocalDate;

public class HoaDon {
    public enum TrangThai {
        CHUA_THANH_TOAN("Chưa thanh toán"),
        DA_THANH_TOAN("Đã thanh toán"),
        QUA_HAN("Quá hạn");

        private final String tenHienThi;
        TrangThai(String t) { this.tenHienThi = t; }
        public String getTenHienThi() { return tenHienThi; }
    }

    private int id;
    private int phongId;
    private String tenPhong;
    private int khachThueId;
    private String tenKhachThue;
    private int thang;
    private int nam;
    private double tienPhong;
    private double tienDien;
    private double tienNuoc;
    private double phiDichVuKhac;
    private double tongTien;
    private TrangThai trangThai;
    private LocalDate ngayTao;
    private LocalDate ngayHanThanhToan;
    private LocalDate ngayThanhToan;
    private String ghiChu;

    public HoaDon() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }
    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }
    public int getKhachThueId() { return khachThueId; }
    public void setKhachThueId(int khachThueId) { this.khachThueId = khachThueId; }
    public String getTenKhachThue() { return tenKhachThue; }
    public void setTenKhachThue(String tenKhachThue) { this.tenKhachThue = tenKhachThue; }
    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }
    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }
    public double getTienPhong() { return tienPhong; }
    public void setTienPhong(double tienPhong) { this.tienPhong = tienPhong; }
    public double getTienDien() { return tienDien; }
    public void setTienDien(double tienDien) { this.tienDien = tienDien; }
    public double getTienNuoc() { return tienNuoc; }
    public void setTienNuoc(double tienNuoc) { this.tienNuoc = tienNuoc; }
    public double getPhiDichVuKhac() { return phiDichVuKhac; }
    public void setPhiDichVuKhac(double p) { this.phiDichVuKhac = p; }
    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public LocalDate getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDate ngayTao) { this.ngayTao = ngayTao; }
    public LocalDate getNgayHanThanhToan() { return ngayHanThanhToan; }
    public void setNgayHanThanhToan(LocalDate d) { this.ngayHanThanhToan = d; }
    public LocalDate getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(LocalDate d) { this.ngayThanhToan = d; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public double tinhTongTien() {
        return tienPhong + tienDien + tienNuoc + phiDichVuKhac;
    }
}

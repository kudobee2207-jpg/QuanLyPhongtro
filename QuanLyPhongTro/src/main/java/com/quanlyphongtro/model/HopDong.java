package com.quanlyphongtro.model;

import java.time.LocalDate;

public class HopDong {
    private int id;
    private int phongId;
    private String tenPhong;
    private int khachThueId;
    private String tenKhachThue;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private double tienThue;
    private double tienCoc;
    private String trangThai; 
    private String dieuKhoan;
    private LocalDate ngayKy;

    public HopDong() {}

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
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public double getTienThue() { return tienThue; }
    public void setTienThue(double tienThue) { this.tienThue = tienThue; }
    public double getTienCoc() { return tienCoc; }
    public void setTienCoc(double tienCoc) { this.tienCoc = tienCoc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getDieuKhoan() { return dieuKhoan; }
    public void setDieuKhoan(String dieuKhoan) { this.dieuKhoan = dieuKhoan; }
    public LocalDate getNgayKy() { return ngayKy; }
    public void setNgayKy(LocalDate ngayKy) { this.ngayKy = ngayKy; }

    public boolean sapHetHan() {
        if (ngayKetThuc == null) return false;
        return LocalDate.now().plusDays(30).isAfter(ngayKetThuc) 
               && LocalDate.now().isBefore(ngayKetThuc);
    }
}

package com.quanlyphongtro.model;

import java.time.LocalDateTime;

public class DienNuoc {
    private int id;
    private int phongId;
    private String tenPhong;
    private String tenKhachThue; // để hiển thị tiện lợi
    private int thang;
    private int nam;
    private int chiSoDienCu;
    private int chiSoDienMoi;
    private int chiSoNuocCu;
    private int chiSoNuocMoi;
    private double donGiaDien;
    private double donGiaNuoc;
    private LocalDateTime ngayNhap;

    public DienNuoc() {
        this.donGiaDien = 3500;
        this.donGiaNuoc = 15000;
        this.ngayNhap = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getTenKhachThue() { return tenKhachThue; }
    public void setTenKhachThue(String tenKhachThue) { this.tenKhachThue = tenKhachThue; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public int getChiSoDienCu() { return chiSoDienCu; }
    public void setChiSoDienCu(int chiSoDienCu) { this.chiSoDienCu = chiSoDienCu; }

    public int getChiSoDienMoi() { return chiSoDienMoi; }
    public void setChiSoDienMoi(int chiSoDienMoi) { this.chiSoDienMoi = chiSoDienMoi; }

    public int getChiSoNuocCu() { return chiSoNuocCu; }
    public void setChiSoNuocCu(int chiSoNuocCu) { this.chiSoNuocCu = chiSoNuocCu; }

    public int getChiSoNuocMoi() { return chiSoNuocMoi; }
    public void setChiSoNuocMoi(int chiSoNuocMoi) { this.chiSoNuocMoi = chiSoNuocMoi; }

    public double getDonGiaDien() { return donGiaDien; }
    public void setDonGiaDien(double donGiaDien) { this.donGiaDien = donGiaDien; }

    public double getDonGiaNuoc() { return donGiaNuoc; }
    public void setDonGiaNuoc(double donGiaNuoc) { this.donGiaNuoc = donGiaNuoc; }

    public LocalDateTime getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(LocalDateTime ngayNhap) { this.ngayNhap = ngayNhap; }

    public int getDienSuDung() {
        return Math.max(0, chiSoDienMoi - chiSoDienCu);
    }

    public int getNuocSuDung() {
        return Math.max(0, chiSoNuocMoi - chiSoNuocCu);
    }

    public double getTienDien() {
        return getDienSuDung() * donGiaDien;
    }

    public double getTienNuoc() {
        return getNuocSuDung() * donGiaNuoc;
    }
}

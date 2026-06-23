package com.quanlyphongtro.model;

import java.time.LocalDate;

public class KhachThue {
    private int id;
    private String hoTen;
    private String soCMND;
    private String soDienThoai;
    private String email;
    private String diaChiThuongTru;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private int phongId;
    private String tenPhong;
    private LocalDate ngayVaoO;
    private String trangThai;
    private String ngheNghiep;
    private String anhDaiDien;

    public KhachThue() {}

    public KhachThue(int id, String hoTen, String soDienThoai, int phongId) {
        this.id = id;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.phongId = phongId;
        this.trangThai = "Đang thuê";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSoCMND() { return soCMND; }
    public void setSoCMND(String soCMND) { this.soCMND = soCMND; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChiThuongTru() { return diaChiThuongTru; }
    public void setDiaChiThuongTru(String dc) { this.diaChiThuongTru = dc; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ns) { this.ngaySinh = ns; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gt) { this.gioiTinh = gt; }
    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }
    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }
    public LocalDate getNgayVaoO() { return ngayVaoO; }
    public void setNgayVaoO(LocalDate ngayVaoO) { this.ngayVaoO = ngayVaoO; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getNgheNghiep() { return ngheNghiep; }
    public void setNgheNghiep(String nn) { this.ngheNghiep = nn; }
    public String getAnhDaiDien() { return anhDaiDien; }
    public void setAnhDaiDien(String add) { this.anhDaiDien = add; }
}

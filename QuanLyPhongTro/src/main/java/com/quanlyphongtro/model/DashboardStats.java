package com.quanlyphongtro.model;

import java.util.List;
import java.util.Map;

public class DashboardStats {
    private int tongSoPhong;
    private int soPhongDaThue;
    private int soPhongTrong;
    private int soPhongDatCoc;
    private int soPhongNoTien;
    private int soPhongDangSua;
    private double doanhThuThang;
    private double doanhThuThangTruoc;
    private double tongConNo;
    private int soHoaDonChuaThanhToan;
    private int soYeuCauSuaChua;
    private int soHopDongSapHetHan;
    
    // Doanh thu 6 tháng
    private Map<String, Double> doanhThu6Thang;

    private List<String> canhBao;

    private List<HoatDong> hoatDongGanDay;

    public record HoatDong(String icon, String noidung, String thoiGian, String loai) {}

    // Getters & Setters
    public int getTongSoPhong() { return tongSoPhong; }
    public void setTongSoPhong(int t) { this.tongSoPhong = t; }
    public int getSoPhongDaThue() { return soPhongDaThue; }
    public void setSoPhongDaThue(int s) { this.soPhongDaThue = s; }
    public int getSoPhongTrong() { return soPhongTrong; }
    public void setSoPhongTrong(int s) { this.soPhongTrong = s; }
    public int getSoPhongDatCoc() { return soPhongDatCoc; }
    public void setSoPhongDatCoc(int s) { this.soPhongDatCoc = s; }
    public int getSoPhongNoTien() { return soPhongNoTien; }
    public void setSoPhongNoTien(int s) { this.soPhongNoTien = s; }
    public int getSoPhongDangSua() { return soPhongDangSua; }
    public void setSoPhongDangSua(int s) { this.soPhongDangSua = s; }
    public double getDoanhThuThang() { return doanhThuThang; }
    public void setDoanhThuThang(double d) { this.doanhThuThang = d; }
    public double getDoanhThuThangTruoc() { return doanhThuThangTruoc; }
    public void setDoanhThuThangTruoc(double d) { this.doanhThuThangTruoc = d; }
    public double getTongConNo() { return tongConNo; }
    public void setTongConNo(double t) { this.tongConNo = t; }
    public int getSoHoaDonChuaThanhToan() { return soHoaDonChuaThanhToan; }
    public void setSoHoaDonChuaThanhToan(int s) { this.soHoaDonChuaThanhToan = s; }
    public int getSoYeuCauSuaChua() { return soYeuCauSuaChua; }
    public void setSoYeuCauSuaChua(int s) { this.soYeuCauSuaChua = s; }
    public int getSoHopDongSapHetHan() { return soHopDongSapHetHan; }
    public void setSoHopDongSapHetHan(int s) { this.soHopDongSapHetHan = s; }
    public Map<String, Double> getDoanhThu6Thang() { return doanhThu6Thang; }
    public void setDoanhThu6Thang(Map<String, Double> m) { this.doanhThu6Thang = m; }
    public List<String> getCanhBao() { return canhBao; }
    public void setCanhBao(List<String> c) { this.canhBao = c; }
    public List<HoatDong> getHoatDongGanDay() { return hoatDongGanDay; }
    public void setHoatDongGanDay(List<HoatDong> h) { this.hoatDongGanDay = h; }

    public double getTyLeThayDoiDoanhThu() {
        if (doanhThuThangTruoc == 0) return 0;
        return ((doanhThuThang - doanhThuThangTruoc) / doanhThuThangTruoc) * 100;
    }
}

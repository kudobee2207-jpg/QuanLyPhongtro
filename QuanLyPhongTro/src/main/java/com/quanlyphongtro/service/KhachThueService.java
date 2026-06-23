package com.quanlyphongtro.service;

import com.quanlyphongtro.database.DatabaseConnection;
import com.quanlyphongtro.model.KhachThue;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachThueService {

    //Lấy danh sách tất cả khách thuê

    public List<KhachThue> getAllKhachThue() {
        List<KhachThue> list = new ArrayList<>();
        String sql = "SELECT k.*, p.ten_phong FROM khach_thue k " +
                     "LEFT JOIN phong p ON k.phong_id = p.id " +
                     "ORDER BY k.id DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(mapRowToKhachThue(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[KhachThueService] Lỗi getAllKhachThue: " + e.getMessage());
        }
        return list;
    }

    //Lấy khách thuê theo phòng
    public List<KhachThue> getKhachThueByPhong(int phongId) {
        List<KhachThue> list = new ArrayList<>();
        String sql = "SELECT k.*, p.ten_phong FROM khach_thue k " +
                     "LEFT JOIN phong p ON k.phong_id = p.id " +
                     "WHERE k.phong_id = ? AND k.trang_thai = N'Đang thuê'";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, phongId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRowToKhachThue(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[KhachThueService] Lỗi getKhachThueByPhong: " + e.getMessage());
        }
        return list;
    }

    //Thêm khách thuê mới
    public boolean addKhachThue(KhachThue k) {
        String sql = "INSERT INTO khach_thue (ho_ten, cccd, sdt, que_quan, phong_id, ngay_bat_dau, trang_thai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, k.getHoTen());
                pstmt.setString(2, k.getSoCMND());
                pstmt.setString(3, k.getSoDienThoai());
                pstmt.setString(4, k.getDiaChiThuongTru());
                pstmt.setInt(5, k.getPhongId());
                
                if (k.getNgayVaoO() != null) {
                    pstmt.setDate(6, Date.valueOf(k.getNgayVaoO()));
                } else {
                    pstmt.setNull(6, Types.DATE);
                }
                
                pstmt.setString(7, k.getTrangThai() != null ? k.getTrangThai() : "Đang thuê");

                int affected = pstmt.executeUpdate();

                // Cập nhật trạng thái phòng thành Đã thuê nếu thành công
                if (affected > 0 && k.getPhongId() > 0) {
                    updatePhongTrangThai(conn, k.getPhongId(), "Đã thuê");
                }

                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[KhachThueService] Lỗi addKhachThue: " + e.getMessage());
            return false;
        }
    }

    //Cập nhật thông tin khách thuê

    public boolean updateKhachThue(KhachThue k) {
        String sql = "UPDATE khach_thue SET ho_ten=?, cccd=?, sdt=?, que_quan=?, phong_id=?, ngay_bat_dau=?, trang_thai=? " +
                     "WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, k.getHoTen());
                pstmt.setString(2, k.getSoCMND());
                pstmt.setString(3, k.getSoDienThoai());
                pstmt.setString(4, k.getDiaChiThuongTru());
                pstmt.setInt(5, k.getPhongId());
                
                if (k.getNgayVaoO() != null) {
                    pstmt.setDate(6, Date.valueOf(k.getNgayVaoO()));
                } else {
                    pstmt.setNull(6, Types.DATE);
                }
                
                pstmt.setString(7, k.getTrangThai());
                pstmt.setInt(8, k.getId());

                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[KhachThueService] Lỗi updateKhachThue: " + e.getMessage());
            return false;
        }
    }

    //Trả phòng / Kết thúc hợp đồng
    public boolean traPhong(int khachThueId, int phongId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            // Update trạng thái khách thuê
            String updateKhach = "UPDATE khach_thue SET trang_thai = N'Đã rời đi' WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateKhach)) {
                pstmt.setInt(1, khachThueId);
                pstmt.executeUpdate();
            }

            // Kiểm tra xem phòng
            String checkKhachSql = "SELECT COUNT(*) FROM khach_thue WHERE phong_id = ? AND trang_thai = N'Đang thuê'";
            try (PreparedStatement pstmt = conn.prepareStatement(checkKhachSql)) {
                pstmt.setInt(1, phongId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    updatePhongTrangThai(conn, phongId, "Trống");
                }
            }

            return true;
        } catch (SQLException e) {
            System.err.println("[KhachThueService] Lỗi traPhong: " + e.getMessage());
            return false;
        }
    }

    private void updatePhongTrangThai(Connection conn, int phongId, String trangThai) throws SQLException {
        String updatePhong = "UPDATE phong SET trang_thai = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(updatePhong)) {
            pstmt.setString(1, trangThai);
            pstmt.setInt(2, phongId);
            pstmt.executeUpdate();
        }
    }

    private KhachThue mapRowToKhachThue(ResultSet rs) throws SQLException {
        KhachThue k = new KhachThue();
        k.setId(rs.getInt("id"));
        k.setHoTen(rs.getString("ho_ten"));
        k.setSoCMND(rs.getString("cccd"));
        k.setSoDienThoai(rs.getString("sdt"));
        k.setDiaChiThuongTru(rs.getString("que_quan"));
        
        k.setPhongId(rs.getInt("phong_id"));
        
        Date ngayVaoO = rs.getDate("ngay_bat_dau");
        if (ngayVaoO != null) k.setNgayVaoO(ngayVaoO.toLocalDate());
        
        k.setTrangThai(rs.getString("trang_thai"));

        try {
            k.setTenPhong(rs.getString("ten_phong"));
        } catch (SQLException ignored) {

        }

        return k;
    }
}

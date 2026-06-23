package com.quanlyphongtro.service;

import com.quanlyphongtro.database.DatabaseConnection;
import com.quanlyphongtro.model.Phong;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongService {

    public List<Phong> getAllPhong() {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT p.*, " +
                     "(SELECT TOP 1 ho_ten FROM khach_thue k WHERE k.phong_id = p.id AND k.trang_thai = N'Đang thuê') as ten_khach_thue " +
                     "FROM phong p ORDER BY p.ten_phong ASC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    Phong p = mapRowToPhong(rs);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi getAllPhong: " + e.getMessage());
        }
        return list;
    }

    //Thêm phòng mới

    public boolean addPhong(Phong p) {
        String sql = "INSERT INTO phong (ten_phong, mo_ta, gia_thue, dien_tich, so_nguoi_toi_da, trang_thai, tang, khu_tro) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, p.getTenPhong());
                pstmt.setString(2, p.getMoTa());
                pstmt.setDouble(3, p.getGiaThue());
                pstmt.setDouble(4, p.getDienTich());
                pstmt.setInt(5, p.getSoNguoiToiDa());
                pstmt.setString(6, p.getTrangThai().getTenHienThi());
                pstmt.setString(7, p.getTang());
                pstmt.setString(8, p.getKhuTro());

                int affected = pstmt.executeUpdate();
                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi addPhong: " + e.getMessage());
            return false;
        }
    }

    //Cập nhật thông tin phòng

    public boolean updatePhong(Phong p) {
        String sql = "UPDATE phong SET ten_phong=?, mo_ta=?, gia_thue=?, dien_tich=?, " +
                     "so_nguoi_toi_da=?, trang_thai=?, tang=?, khu_tro=? WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, p.getTenPhong());
                pstmt.setString(2, p.getMoTa());
                pstmt.setDouble(3, p.getGiaThue());
                pstmt.setDouble(4, p.getDienTich());
                pstmt.setInt(5, p.getSoNguoiToiDa());
                pstmt.setString(6, p.getTrangThai().getTenHienThi());
                pstmt.setString(7, p.getTang());
                pstmt.setString(8, p.getKhuTro());
                pstmt.setInt(9, p.getId());

                int affected = pstmt.executeUpdate();
                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi updatePhong: " + e.getMessage());
            return false;
        }
    }

    //Xóa phòng (chỉ xóa khi phòng trống và không có lịch sử phức tạp)
    public boolean deletePhong(int id) {
        String sql = "DELETE FROM phong WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                int affected = pstmt.executeUpdate();
                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi deletePhong: " + e.getMessage());
            return false; // Có thể lỗi khóa ngoại nếu phòng đã từng có khách
        }
    }

    //Cập nhật trạng thái phòng
    public boolean updateTrangThai(int id, Phong.TrangThai trangThai) {
        String sql = "UPDATE phong SET trang_thai=? WHERE id=?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, trangThai.getTenHienThi());
                pstmt.setInt(2, id);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi updateTrangThai: " + e.getMessage());
            return false;
        }
    }

    //Tìm phòng đang trống
    public List<Phong> getPhongTrong() {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT * FROM phong WHERE trang_thai = N'Trống' ORDER BY ten_phong";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(mapRowToPhong(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[PhongService] Lỗi getPhongTrong: " + e.getMessage());
        }
        return list;
    }

    // Helper map ResultSet sang Object Phong
    private Phong mapRowToPhong(ResultSet rs) throws SQLException {
        Phong p = new Phong();
        p.setId(rs.getInt("id"));
        p.setTenPhong(rs.getString("ten_phong"));
        p.setMoTa(rs.getString("mo_ta"));
        p.setGiaThue(rs.getDouble("gia_thue"));
        p.setDienTich(rs.getDouble("dien_tich"));
        p.setSoNguoiToiDa(rs.getInt("so_nguoi_toi_da"));
        p.setTrangThai(Phong.TrangThai.fromString(rs.getString("trang_thai")));
        p.setTang(rs.getString("tang"));
        p.setKhuTro(rs.getString("khu_tro"));

        try {
            String tenKhach = rs.getString("ten_khach_thue");
            if (tenKhach != null) {
                p.setTenKhachThue(tenKhach);
            }
        } catch (SQLException ignored) {
            // Cột có thể không tồn tại trong một số truy vấn, bỏ qua
        }

        return p;
    }
}

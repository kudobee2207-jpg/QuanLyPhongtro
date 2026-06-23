package com.quanlyphongtro.service;

import com.quanlyphongtro.database.DatabaseConnection;
import com.quanlyphongtro.model.DienNuoc;
import com.quanlyphongtro.model.Phong;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DienNuocService {

    private final PhongService phongService = new PhongService();

    public List<DienNuoc> getDienNuocByThangNam(int thang, int nam) {
        List<DienNuoc> list = new ArrayList<>();
        List<Phong> activeRooms = phongService.getAllPhong(); // Lấy tất cả phòng

        String sql = "SELECT * FROM dien_nuoc WHERE thang = ? AND nam = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            // Lấy danh sách đã lưu trong DB trước
            List<DienNuoc> savedList = new ArrayList<>();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, thang);
                pstmt.setInt(2, nam);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        DienNuoc dn = mapRowToDienNuoc(rs);
                        savedList.add(dn);
                    }
                }
            }

            // Map qua toàn bộ phòng để đảm bảo phòng nào cũng hiển thị
            for (Phong p : activeRooms) {
                // Chỉ hiển thị phòng đang thuê hoặc đang nợ để ghi điện nước (hoặc có dữ liệu đã ghi sẵn)
                boolean isOccupied = "Đã thuê".equals(p.getTrangThai()) || "Đang nợ".equals(p.getTrangThai());
                
                DienNuoc found = savedList.stream()
                        .filter(d -> d.getPhongId() == p.getId())
                        .findFirst()
                        .orElse(null);

                if (found != null) {
                    found.setTenPhong(p.getTenPhong());
                    list.add(found);
                } else if (isOccupied) {
                    // Tạo bản ghi tạm thời chưa lưu
                    DienNuoc temp = new DienNuoc();
                    temp.setPhongId(p.getId());
                    temp.setTenPhong(p.getTenPhong());
                    temp.setThang(thang);
                    temp.setNam(nam);
                    
                    // Lấy chỉ số cũ kế thừa từ tháng trước đó
                    DienNuoc latest = getLatestDienNuocBefore(conn, p.getId(), thang, nam);
                    if (latest != null) {
                        temp.setChiSoDienCu(latest.getChiSoDienMoi());
                        temp.setChiSoNuocCu(latest.getChiSoNuocMoi());
                        temp.setDonGiaDien(latest.getDonGiaDien());
                        temp.setDonGiaNuoc(latest.getDonGiaNuoc());
                    } else {
                        // Mặc định ban đầu
                        temp.setChiSoDienCu(0);
                        temp.setChiSoNuocCu(0);
                    }
                    temp.setChiSoDienMoi(temp.getChiSoDienCu());
                    temp.setChiSoNuocMoi(temp.getChiSoNuocCu());
                    
                    list.add(temp);
                }
            }
        } catch (SQLException e) {
            System.err.println("[DienNuocService] Lỗi getDienNuocByThangNam: " + e.getMessage());
        }

        return list;
    }

    /**
     * Lấy bản ghi điện nước cụ thể của phòng trong tháng/năm
     */
    public DienNuoc getDienNuocByPhongThangNam(int phongId, int thang, int nam) {
        String sql = "SELECT * FROM dien_nuoc WHERE phong_id = ? AND thang = ? AND nam = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return null;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, phongId);
                pstmt.setInt(2, thang);
                pstmt.setInt(3, nam);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToDienNuoc(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[DienNuocService] Lỗi getDienNuocByPhongThangNam: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lưu chỉ số điện nước (Thêm mới hoặc Cập nhật)
     */
    public boolean saveDienNuoc(DienNuoc dn) {
        // Kiểm tra xem đã tồn tại bản ghi trong tháng/năm chưa
        DienNuoc existing = getDienNuocByPhongThangNam(dn.getPhongId(), dn.getThang(), dn.getNam());

        if (existing != null) {
            // Update
            String sql = "UPDATE dien_nuoc SET chi_so_dien_cu = ?, chi_so_dien_moi = ?, " +
                         "chi_so_nuoc_cu = ?, chi_so_nuoc_moi = ?, don_gia_dien = ?, don_gia_nuoc = ?, ngay_nhap = GETDATE() " +
                         "WHERE id = ?";
            try {
                Connection conn = DatabaseConnection.getConnection();
                if (conn == null) return false;
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, dn.getChiSoDienCu());
                    pstmt.setInt(2, dn.getChiSoDienMoi());
                    pstmt.setInt(3, dn.getChiSoNuocCu());
                    pstmt.setInt(4, dn.getChiSoNuocMoi());
                    pstmt.setDouble(5, dn.getDonGiaDien());
                    pstmt.setDouble(6, dn.getDonGiaNuoc());
                    pstmt.setInt(7, existing.getId());
                    return pstmt.executeUpdate() > 0;
                }
            } catch (SQLException e) {
                System.err.println("[DienNuocService] Lỗi update dien_nuoc: " + e.getMessage());
                return false;
            }
        } else {
            // Insert
            String sql = "INSERT INTO dien_nuoc (phong_id, thang, nam, chi_so_dien_cu, chi_so_dien_moi, " +
                         "chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_dien, don_gia_nuoc, ngay_nhap) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";
            try {
                Connection conn = DatabaseConnection.getConnection();
                if (conn == null) return false;
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, dn.getPhongId());
                    pstmt.setInt(2, dn.getThang());
                    pstmt.setInt(3, dn.getNam());
                    pstmt.setInt(4, dn.getChiSoDienCu());
                    pstmt.setInt(5, dn.getChiSoDienMoi());
                    pstmt.setInt(6, dn.getChiSoNuocCu());
                    pstmt.setInt(7, dn.getChiSoNuocMoi());
                    pstmt.setDouble(8, dn.getDonGiaDien());
                    pstmt.setDouble(9, dn.getDonGiaNuoc());
                    return pstmt.executeUpdate() > 0;
                }
            } catch (SQLException e) {
                System.err.println("[DienNuocService] Lỗi insert dien_nuoc: " + e.getMessage());
                return false;
            }
        }
    }

    /**
     * Lấy chỉ số điện nước mới nhất trước mốc thời gian (thang, nam) để làm chỉ số cũ
     */
    private DienNuoc getLatestDienNuocBefore(Connection conn, int phongId, int thang, int nam) throws SQLException {
        // Lấy bản ghi có nam*12 + thang lớn nhất nhưng nhỏ hơn nam*12 + thang hiện tại
        String sql = "SELECT TOP 1 * FROM dien_nuoc " +
                     "WHERE phong_id = ? AND (nam * 12 + thang) < (? * 12 + ?) " +
                     "ORDER BY nam DESC, thang DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, phongId);
            pstmt.setInt(2, nam);
            pstmt.setInt(3, thang);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDienNuoc(rs);
                }
            }
        }
        return null;
    }

    private DienNuoc mapRowToDienNuoc(ResultSet rs) throws SQLException {
        DienNuoc dn = new DienNuoc();
        dn.setId(rs.getInt("id"));
        dn.setPhongId(rs.getInt("phong_id"));
        dn.setThang(rs.getInt("thang"));
        dn.setNam(rs.getInt("nam"));
        dn.setChiSoDienCu(rs.getInt("chi_so_dien_cu"));
        dn.setChiSoDienMoi(rs.getInt("chi_so_dien_moi"));
        dn.setChiSoNuocCu(rs.getInt("chi_so_nuoc_cu"));
        dn.setChiSoNuocMoi(rs.getInt("chi_so_nuoc_moi"));
        dn.setDonGiaDien(rs.getDouble("don_gia_dien"));
        dn.setDonGiaNuoc(rs.getDouble("don_gia_nuoc"));
        
        Timestamp ts = rs.getTimestamp("ngay_nhap");
        if (ts != null) dn.setNgayNhap(ts.toLocalDateTime());
        
        return dn;
    }
}

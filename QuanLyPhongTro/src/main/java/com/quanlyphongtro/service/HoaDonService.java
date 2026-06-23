package com.quanlyphongtro.service;

import com.quanlyphongtro.database.DatabaseConnection;
import com.quanlyphongtro.model.DienNuoc;
import com.quanlyphongtro.model.HoaDon;
import com.quanlyphongtro.model.KhachThue;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoaDonService {

    private final KhachThueService khachThueService = new KhachThueService();
    private final DienNuocService dienNuocService = new DienNuocService();

    //Lấy tất cả hóa đơn kèm thông tin tên phòng và tên khách thue
    public List<HoaDon> getAllHoaDon() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT h.*, p.ten_phong, k.ho_ten " +
                     "FROM hoa_don h " +
                     "LEFT JOIN phong p ON h.phong_id = p.id " +
                     "LEFT JOIN khach_thue k ON h.khach_thue_id = k.id " +
                     "ORDER BY h.nam DESC, h.thang DESC, h.id DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapRowToHoaDon(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi getAllHoaDon: " + e.getMessage());
        }
        return list;
    }

    //Lấy danh sách hóa đơn lọc theo Tháng & Năm
    public List<HoaDon> getHoaDonByThangNam(int thang, int nam) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT h.*, p.ten_phong, k.ho_ten " +
                     "FROM hoa_don h " +
                     "LEFT JOIN phong p ON h.phong_id = p.id " +
                     "LEFT JOIN khach_thue k ON h.khach_thue_id = k.id " +
                     "WHERE h.thang = ? AND h.nam = ? " +
                     "ORDER BY h.id DESC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return list;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, thang);
                pstmt.setInt(2, nam);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRowToHoaDon(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi getHoaDonByThangNam: " + e.getMessage());
        }
        return list;
    }

    //Tạo hóa đơn mới
    public boolean addHoaDon(HoaDon hd) {
        String sql = "INSERT INTO hoa_don (phong_id, khach_thue_id, thang, nam, tien_phong, tien_dien, tien_nuoc, phi_dich_vu_khac, tong_tien, trang_thai, ngay_tao, ngay_han_thanh_toan, ngay_thanh_toan, ghi_chu) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, hd.getPhongId());
                pstmt.setInt(2, hd.getKhachThueId());
                pstmt.setInt(3, hd.getThang());
                pstmt.setInt(4, hd.getNam());
                pstmt.setDouble(5, hd.getTienPhong());
                pstmt.setDouble(6, hd.getTienDien());
                pstmt.setDouble(7, hd.getTienNuoc());
                pstmt.setDouble(8, hd.getPhiDichVuKhac());
                pstmt.setDouble(9, hd.tinhTongTien());
                pstmt.setString(10, hd.getTrangThai() != null ? hd.getTrangThai().getTenHienThi() : "Chưa thanh toán");
                
                pstmt.setDate(11, Date.valueOf(hd.getNgayTao() != null ? hd.getNgayTao() : LocalDate.now()));
                
                if (hd.getNgayHanThanhToan() != null) {
                    pstmt.setDate(12, Date.valueOf(hd.getNgayHanThanhToan()));
                } else {
                    pstmt.setDate(12, Date.valueOf(LocalDate.now().plusDays(7))); // Hạn 7 ngày
                }

                if (hd.getNgayThanhToan() != null) {
                    pstmt.setDate(13, Date.valueOf(hd.getNgayThanhToan()));
                } else {
                    pstmt.setNull(13, Types.DATE);
                }

                pstmt.setString(14, hd.getGhiChu());

                int affected = pstmt.executeUpdate();
                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi addHoaDon: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTrangThai(int id, String trangThai, LocalDate ngayThanhToan) {
        String sql = "UPDATE hoa_don SET trang_thai = ?, ngay_thanh_toan = ? WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, trangThai);
                if (ngayThanhToan != null) {
                    pstmt.setDate(2, Date.valueOf(ngayThanhToan));
                } else {
                    pstmt.setNull(2, Types.DATE);
                }
                pstmt.setInt(3, id);

                int affected = pstmt.executeUpdate();
                
                // Nếu thanh toán hóa đơn thì cập nhật trạng thái phòng tương ứng
                if (affected > 0) {
                    updatePhongTrangThaiTheoHoaDon(conn, id, trangThai);
                }

                return affected > 0;
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi updateTrangThai: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteHoaDon(int id) {
        String sql = "DELETE FROM hoa_don WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi deleteHoaDon: " + e.getMessage());
            return false;
        }
    }

    public int generateBulkHoaDon(int thang, int nam) {
        int count = 0;
        List<KhachThue> activeTenants = khachThueService.getAllKhachThue();

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return 0;

            for (KhachThue tenant : activeTenants) {
                if (!"Đang thuê".equals(tenant.getTrangThai())) continue;

                // Kiểm tra xem phòng này đã có hóa đơn tháng này chưa
                if (isHoaDonExist(conn, tenant.getPhongId(), thang, nam)) {
                    continue; // Bỏ qua nếu đã có hóa đơn
                }

                // Lấy tiền phòng hiện tại của phòng đó
                double giaPhong = getGiaPhong(conn, tenant.getPhongId());

                // Lấy chỉ số điện nước đã ghi trong tháng này
                DienNuoc dn = dienNuocService.getDienNuocByPhongThangNam(tenant.getPhongId(), thang, nam);
                double tienDien = 0;
                double tienNuoc = 0;

                if (dn != null) {
                    tienDien = dn.getTienDien();
                    tienNuoc = dn.getTienNuoc();
                }

                // Tạo đối tượng HoaDon
                HoaDon hd = new HoaDon();
                hd.setPhongId(tenant.getPhongId());
                hd.setKhachThueId(tenant.getId());
                hd.setThang(thang);
                hd.setNam(nam);
                hd.setTienPhong(giaPhong);
                hd.setTienDien(tienDien);
                hd.setTienNuoc(tienNuoc);
                hd.setPhiDichVuKhac(0); // Mặc định dịch vụ khác là 0
                hd.setTongTien(hd.tinhTongTien());
                hd.setTrangThai(HoaDon.TrangThai.CHUA_THANH_TOAN);
                hd.setNgayTao(LocalDate.now());
                hd.setNgayHanThanhToan(LocalDate.now().plusDays(10)); // Hạn thanh toán 10 ngày sau
                hd.setGhiChu("Hóa đơn tháng " + thang + "/" + nam + " (Tự động sinh)");

                if (addHoaDon(hd)) {
                    count++;
                }
            }
        } catch (SQLException e) {
            System.err.println("[HoaDonService] Lỗi generateBulkHoaDon: " + e.getMessage());
        }

        return count;
    }

    private boolean isHoaDonExist(Connection conn, int phongId, int thang, int nam) throws SQLException {
        String sql = "SELECT COUNT(*) FROM hoa_don WHERE phong_id = ? AND thang = ? AND nam = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, phongId);
            pstmt.setInt(2, thang);
            pstmt.setInt(3, nam);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private double getGiaPhong(Connection conn, int phongId) throws SQLException {
        String sql = "SELECT gia_thue FROM phong WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, phongId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("gia_thue");
                }
            }
        }
        return 0;
    }

    private void updatePhongTrangThaiTheoHoaDon(Connection conn, int hoaDonId, String trangThaiHoaDon) throws SQLException {
        // Tìm phongId từ hoaDonId
        int phongId = -1;
        String findPhong = "SELECT phong_id FROM hoa_don WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(findPhong)) {
            pstmt.setInt(1, hoaDonId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) phongId = rs.getInt("phong_id");
            }
        }

        if (phongId != -1) {
            String newStatus = "Đã thuê";
            if ("Chưa thanh toán".equals(trangThaiHoaDon) || "Quá hạn".equals(trangThaiHoaDon)) {
                newStatus = "Đang nợ";
            }
            
            String updatePhong = "UPDATE phong SET trang_thai = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updatePhong)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, phongId);
                pstmt.executeUpdate();
            }
        }
    }

    private HoaDon mapRowToHoaDon(ResultSet rs) throws SQLException {
        HoaDon hd = new HoaDon();
        hd.setId(rs.getInt("id"));
        hd.setPhongId(rs.getInt("phong_id"));
        hd.setKhachThueId(rs.getInt("khach_thue_id"));
        hd.setThang(rs.getInt("thang"));
        hd.setNam(rs.getInt("nam"));
        hd.setTienPhong(rs.getDouble("tien_phong"));
        hd.setTienDien(rs.getDouble("tien_dien"));
        hd.setTienNuoc(rs.getDouble("tien_nuoc"));
        hd.setPhiDichVuKhac(rs.getDouble("phi_dich_vu_khac"));
        hd.setTongTien(rs.getDouble("tong_tien"));
        
        String st = rs.getString("trang_thai");
        if ("Đã thanh toán".equals(st)) {
            hd.setTrangThai(HoaDon.TrangThai.DA_THANH_TOAN);
        } else if ("Quá hạn".equals(st)) {
            hd.setTrangThai(HoaDon.TrangThai.QUA_HAN);
        } else {
            hd.setTrangThai(HoaDon.TrangThai.CHUA_THANH_TOAN);
        }

        Date ngayTao = rs.getDate("ngay_tao");
        if (ngayTao != null) hd.setNgayTao(ngayTao.toLocalDate());

        Date ngayHan = rs.getDate("ngay_han_thanh_toan");
        if (ngayHan != null) hd.setNgayHanThanhToan(ngayHan.toLocalDate());

        Date ngayThanhToan = rs.getDate("ngay_thanh_toan");
        if (ngayThanhToan != null) hd.setNgayThanhToan(ngayThanhToan.toLocalDate());

        hd.setGhiChu(rs.getString("ghi_chu"));
        
        try {
            hd.setTenPhong(rs.getString("ten_phong"));
            hd.setTenKhachThue(rs.getString("ho_ten"));
        } catch (SQLException ignored) {}

        return hd;
    }
}

package com.quanlyphongtro.service;

import com.quanlyphongtro.database.DatabaseConnection;
import com.quanlyphongtro.model.DashboardStats;
import com.quanlyphongtro.model.Phong;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

public class DashboardService {

    /**
     * Lấy toàn bộ thống kê dashboard
     */
    public DashboardStats getDashboardStats(int thang, int nam) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            return loadFromDatabase(conn, thang, nam);
        } catch (SQLException e) {
            System.err.println("[Service] DB không khả dụng, dùng dữ liệu mẫu: " + e.getMessage());
            return getSampleStats();
        }
    }

    private DashboardStats loadFromDatabase(Connection conn, int thang, int nam) throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Statement stmt = conn.createStatement()) {

            // Đếm phòng theo trạng thái
            ResultSet rs = stmt.executeQuery("""
                SELECT trang_thai, COUNT(*) as cnt 
                FROM phong 
                GROUP BY trang_thai
            """);
            int tong = 0;
            while (rs.next()) {
                String trangThai = rs.getString("trang_thai");
                int cnt = rs.getInt("cnt");
                tong += cnt;
                switch (trangThai) {
                    case "Đã thuê" -> stats.setSoPhongDaThue(cnt);
                    case "Trống" -> stats.setSoPhongTrong(cnt);
                    case "Đặt cọc" -> stats.setSoPhongDatCoc(cnt);
                    case "Nợ tiền" -> stats.setSoPhongNoTien(cnt);
                    case "Đang sửa" -> stats.setSoPhongDangSua(cnt);
                }
            }
            stats.setTongSoPhong(tong);

            // Doanh thu tháng hiện tại
            rs = stmt.executeQuery(String.format("""
                SELECT ISNULL(SUM(tong_tien), 0) as doanh_thu
                FROM hoa_don
                WHERE thang = %d AND nam = %d AND trang_thai = N'Đã thanh toán'
            """, thang, nam));
            if (rs.next()) stats.setDoanhThuThang(rs.getDouble("doanh_thu"));

            // Doanh thu tháng trước
            int thangTruoc = thang == 1 ? 12 : thang - 1;
            int namTruoc = thang == 1 ? nam - 1 : nam;
            rs = stmt.executeQuery(String.format("""
                SELECT ISNULL(SUM(tong_tien), 0) as doanh_thu
                FROM hoa_don
                WHERE thang = %d AND nam = %d AND trang_thai = N'Đã thanh toán'
            """, thangTruoc, namTruoc));
            if (rs.next()) stats.setDoanhThuThangTruoc(rs.getDouble("doanh_thu"));

            // Hóa đơn chưa thanh toán
            rs = stmt.executeQuery("""
                SELECT COUNT(*) as cnt, ISNULL(SUM(tong_tien), 0) as tong_no
                FROM hoa_don
                WHERE trang_thai IN (N'Chưa thanh toán', N'Quá hạn')
            """);
            if (rs.next()) {
                stats.setSoHoaDonChuaThanhToan(rs.getInt("cnt"));
                stats.setTongConNo(rs.getDouble("tong_no"));
            }

            // Yêu cầu sửa chữa
            rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM sua_chua WHERE trang_thai != N'Hoàn thành'");
            if (rs.next()) stats.setSoYeuCauSuaChua(rs.getInt("cnt"));

            // Hợp đồng sắp hết hạn (trong 30 ngày)
            rs = stmt.executeQuery("""
                SELECT COUNT(*) as cnt FROM hop_dong
                WHERE trang_thai = N'Còn hiệu lực'
                AND ngay_ket_thuc BETWEEN GETDATE() AND DATEADD(day, 30, GETDATE())
            """);
            if (rs.next()) stats.setSoHopDongSapHetHan(rs.getInt("cnt"));

            // Doanh thu 6 tháng gần nhất
            stats.setDoanhThu6Thang(getDoanhThu6Thang(conn, thang, nam));

            // Cảnh báo
            stats.setCanhBao(getCanhBao(conn));

            // Hoạt động gần đây
            stats.setHoatDongGanDay(getHoatDongGanDay(conn));
        }
        return stats;
    }

    private Map<String, Double> getDoanhThu6Thang(Connection conn, int thangHienTai, int namHienTai) {
        Map<String, Double> result = new LinkedHashMap<>();
        Locale vi = new Locale("vi", "VN");

        for (int i = 5; i >= 0; i--) {
            int thang = thangHienTai - i;
            int nam = namHienTai;
            if (thang <= 0) { thang += 12; nam--; }

            String label = "T" + thang + "/" + (nam % 100);
            double doanhThu = 0;
            try (var stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery(String.format(
                    "SELECT ISNULL(SUM(tong_tien), 0) as dt FROM hoa_don WHERE thang=%d AND nam=%d AND trang_thai=N'Đã thanh toán'",
                    thang, nam));
                if (rs.next()) doanhThu = rs.getDouble("dt");
            } catch (SQLException e) {
                // ignore
            }
            result.put(label, doanhThu);
        }
        return result;
    }

    private List<String> getCanhBao(Connection conn) {
        List<String> canhBao = new ArrayList<>();
        try (Statement stmt = conn.createStatement()) {
            // Hóa đơn quá hạn
            ResultSet rs = stmt.executeQuery("""
                SELECT p.ten_phong FROM hoa_don h
                JOIN phong p ON h.phong_id = p.id
                WHERE h.trang_thai = N'Quá hạn'
            """);
            while (rs.next()) {
                canhBao.add("Phòng " + rs.getString("ten_phong") + " có hóa đơn quá hạn");
            }

            // Hợp đồng sắp hết hạn
            rs = stmt.executeQuery("""
                SELECT p.ten_phong, hd.ngay_ket_thuc FROM hop_dong hd
                JOIN phong p ON hd.phong_id = p.id
                WHERE hd.trang_thai = N'Còn hiệu lực'
                AND hd.ngay_ket_thuc BETWEEN GETDATE() AND DATEADD(day, 30, GETDATE())
            """);
            while (rs.next()) {
                canhBao.add("Phòng " + rs.getString("ten_phong") + " sắp hết hạn hợp đồng");
            }

            // Yêu cầu sửa chữa chờ xử lý
            rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM sua_chua WHERE trang_thai = N'Chờ xử lý'");
            if (rs.next() && rs.getInt("cnt") > 0) {
                canhBao.add("Có " + rs.getInt("cnt") + " yêu cầu sửa chữa đang chờ xử lý");
            }

            // Chưa nhập điện nước
            LocalDate now = LocalDate.now();
            rs = stmt.executeQuery(String.format("""
                SELECT COUNT(*) as cnt FROM phong p
                WHERE p.trang_thai = N'Đã thuê'
                AND p.id NOT IN (SELECT phong_id FROM dien_nuoc WHERE thang=%d AND nam=%d)
            """, now.getMonthValue(), now.getYear()));
            if (rs.next() && rs.getInt("cnt") > 0) {
                canhBao.add(rs.getInt("cnt") + " phòng chưa nhập chỉ số điện nước tháng này");
            }

        } catch (SQLException e) {
            canhBao.add("Không thể tải dữ liệu cảnh báo");
        }
        return canhBao;
    }

    private List<DashboardStats.HoatDong> getHoatDongGanDay(Connection conn) {
        List<DashboardStats.HoatDong> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("""
                SELECT TOP 8
                    'Hóa đơn' as loai,
                    N'Phòng ' + p.ten_phong + N' - ' + h.trang_thai as noi_dung,
                    FORMAT(h.ngay_tao, N'HH:mm dd/MM/yyyy') as thoi_gian
                FROM hoa_don h JOIN phong p ON h.phong_id = p.id
                ORDER BY h.ngay_tao DESC
            """);
            while (rs.next()) {
                list.add(new DashboardStats.HoatDong(
                    "HD", rs.getString("noi_dung"), rs.getString("thoi_gian"), rs.getString("loai")
                ));
            }
        } catch (SQLException e) {
            // Fallback
        }
        if (list.isEmpty()) {
            list = getSampleActivities();
        }
        return list;
    }

    /**
     * Lấy danh sách phòng với thông tin đầy đủ
     */
    public List<Phong> getAllPhong() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            return loadPhongFromDB(conn);
        } catch (SQLException e) {
            System.err.println("[Service] Dùng phòng mẫu: " + e.getMessage());
            return getSamplePhong();
        }
    }

    private List<Phong> loadPhongFromDB(Connection conn) throws SQLException {
        List<Phong> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("""
                SELECT p.*, 
                       kt.ho_ten as ten_khach,
                       kt.so_dien_thoai,
                       ISNULL((SELECT COUNT(*) FROM khach_thue WHERE phong_id = p.id AND trang_thai = N'Đang thuê'), 0) as so_nguoi,
                       ISNULL((SELECT SUM(tong_tien) FROM hoa_don WHERE phong_id = p.id AND trang_thai IN (N'Chưa thanh toán', N'Quá hạn')), 0) as con_no,
                       hd.ngay_ket_thuc
                FROM phong p
                LEFT JOIN khach_thue kt ON kt.phong_id = p.id AND kt.trang_thai = N'Đang thuê'
                LEFT JOIN hop_dong hd ON hd.phong_id = p.id AND hd.trang_thai = N'Còn hiệu lực'
                ORDER BY p.tang, p.ten_phong
             """)) {
            while (rs.next()) {
                Phong p = new Phong();
                p.setId(rs.getInt("id"));
                p.setTenPhong(rs.getString("ten_phong"));
                p.setGiaThue(rs.getDouble("gia_thue"));
                p.setTrangThai(Phong.TrangThai.fromString(rs.getString("trang_thai")));
                p.setTang(rs.getString("tang"));
                p.setKhuTro(rs.getString("khu_tro"));
                p.setTenKhachThue(rs.getString("ten_khach"));
                p.setSoNguoiHienTai(rs.getInt("so_nguoi"));
                p.setConNo(rs.getDouble("con_no"));
                p.setDienTich(rs.getDouble("dien_tich"));
                p.setSoNguoiToiDa(rs.getInt("so_nguoi_toi_da"));
                String ngayHetHan = rs.getString("ngay_ket_thuc");
                if (ngayHetHan != null) {
                    p.setNgayHetHopDong(LocalDate.parse(ngayHetHan.substring(0, 10)));
                }
                list.add(p);
            }
        }
        return list;
    }

    // ============ DỮ LIỆU MẪU FALLBACK ============
    public static DashboardStats getSampleStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTongSoPhong(8);
        stats.setSoPhongDaThue(3);
        stats.setSoPhongTrong(2);
        stats.setSoPhongDatCoc(1);
        stats.setSoPhongNoTien(1);
        stats.setSoPhongDangSua(1);
        stats.setDoanhThuThang(12_460_000);
        stats.setDoanhThuThangTruoc(11_200_000);
        stats.setTongConNo(6_100_000);
        stats.setSoHoaDonChuaThanhToan(3);
        stats.setSoYeuCauSuaChua(2);
        stats.setSoHopDongSapHetHan(1);

        // Doanh thu 6 tháng mẫu
        Map<String, Double> doanhThu = new LinkedHashMap<>();
        doanhThu.put("T12/24", 9_800_000.0);
        doanhThu.put("T1/25", 10_200_000.0);
        doanhThu.put("T2/25", 10_500_000.0);
        doanhThu.put("T3/25", 11_000_000.0);
        doanhThu.put("T4/25", 11_200_000.0);
        doanhThu.put("T5/25", 12_460_000.0);
        stats.setDoanhThu6Thang(doanhThu);

        // Cảnh báo mẫu
        stats.setCanhBao(List.of(
            "Phòng P102 chưa thanh toán hóa đơn tháng này",
            "Phòng P201 sắp hết hạn hợp đồng (còn 15 ngày)",
            "Chưa nhập chỉ số điện nước cho 5 phòng tháng này",
            "Có 2 yêu cầu sửa chữa đang chờ xử lý",
            "Phòng P203 có hóa đơn quá hạn 10 ngày"
        ));

        // Hoạt động mẫu
        stats.setHoatDongGanDay(getSampleActivities());
        return stats;
    }

    private static List<DashboardStats.HoatDong> getSampleActivities() {
        return List.of(
            new DashboardStats.HoatDong("TT", "Phòng P101 đã thanh toán hóa đơn tháng 5", "09:30 hôm nay", "Thanh toán"),
            new DashboardStats.HoatDong("HD", "Tạo hóa đơn tháng 5 cho 5 phòng", "08:00 hôm nay", "Hóa đơn"),
            new DashboardStats.HoatDong("SC", "P302 gửi yêu cầu sửa vòi nước", "Hôm qua 16:45", "Sửa chữa"),
            new DashboardStats.HoatDong("KH", "Khách Phạm Thị Dung ký hợp đồng P202", "Hôm qua 10:00", "Hợp đồng"),
            new DashboardStats.HoatDong("DN", "Nhập chỉ số điện nước P101, P102, P201", "20/05 14:30", "Điện nước"),
            new DashboardStats.HoatDong("PT", "Thêm phòng P302 vào hệ thống", "18/05 09:00", "Phòng")
        );
    }

    public static List<Phong> getSamplePhong() {
        List<Phong> list = new ArrayList<>();

        Object[][] data = {
            {1, "P101", 2_500_000.0, Phong.TrangThai.DA_THUE, "Nguyễn Văn An", 1, 0.0, "Tầng 1"},
            {2, "P102", 2_500_000.0, Phong.TrangThai.DA_THUE, "Trần Thị Bình", 1, 2_870_000.0, "Tầng 1"},
            {3, "P103", 2_800_000.0, Phong.TrangThai.TRONG, null, 0, 0.0, "Tầng 1"},
            {4, "P201", 3_000_000.0, Phong.TrangThai.DA_THUE, "Lê Văn Cường", 1, 0.0, "Tầng 2"},
            {5, "P202", 2_800_000.0, Phong.TrangThai.DAT_COC, "Phạm Thị Dung", 1, 3_215_000.0, "Tầng 2"},
            {6, "P203", 2_500_000.0, Phong.TrangThai.NO_TIEN, "Hoàng Văn Em", 1, 2_885_000.0, "Tầng 2"},
            {7, "P301", 3_500_000.0, Phong.TrangThai.TRONG, null, 0, 0.0, "Tầng 3"},
            {8, "P302", 3_500_000.0, Phong.TrangThai.DANG_SUA, null, 0, 0.0, "Tầng 3"},
        };

        for (Object[] d : data) {
            Phong p = new Phong();
            p.setId((int) d[0]);
            p.setTenPhong((String) d[1]);
            p.setGiaThue((double) d[2]);
            p.setTrangThai((Phong.TrangThai) d[3]);
            p.setTenKhachThue((String) d[4]);
            p.setSoNguoiHienTai((int) d[5]);
            p.setConNo((double) d[6]);
            p.setTang((String) d[7]);
            p.setKhuTro("Khu A");
            p.setDienTich(25.0);
            p.setSoNguoiToiDa(2);
            list.add(p);
        }
        return list;
    }
}

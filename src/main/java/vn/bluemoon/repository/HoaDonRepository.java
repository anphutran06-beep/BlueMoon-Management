package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.HoaDonSummary;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonRepository {

    private static final String BASE_INVOICE_SELECT = """
            SELECT hd.MaHD,
                   hd.MaHo,
                   hgd.MaPhong,
                   COALESCE(nk.HoTen, N'Chưa cập nhật') AS TenChuHo,
                   COALESCE(nk.SoDienThoai, '') AS SoDienThoai,
                   hd.Thang,
                   hd.Nam,
                   hd.TongTien,
                   COALESCE(tt.DaThanhToan, 0) AS DaThanhToan,
                   CASE
                       WHEN hd.TongTien - COALESCE(tt.DaThanhToan, 0) > 0
                       THEN hd.TongTien - COALESCE(tt.DaThanhToan, 0)
                       ELSE 0
                   END AS ConNo,
                   hd.TrangThai,
                   hd.HanChot,
                   hd.NgayTao
            FROM HoaDon hd
            INNER JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
            LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
            LEFT JOIN (
                SELECT MaHD, SUM(SoTien) AS DaThanhToan
                FROM ThanhToan
                WHERE TrangThai = N'Thành công'
                GROUP BY MaHD
            ) tt ON hd.MaHD = tt.MaHD
            """;

    public int markOverdueInvoices() throws SQLException {
        String sql = """
                UPDATE HoaDon
                SET TrangThai = N'Quá hạn'
                WHERE HanChot < CAST(GETDATE() AS DATE)
                  AND TrangThai IN (N'Chưa thanh toán', N'Thanh toán một phần')
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }

    public List<HoaDonSummary> findInvoices(Integer thang, Integer nam, String trangThai, String keyword)
            throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_INVOICE_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (thang != null) {
            sql.append(" AND hd.Thang = ? ");
            params.add(thang);
        }
        if (nam != null) {
            sql.append(" AND hd.Nam = ? ");
            params.add(nam);
        }
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append(" AND hd.TrangThai = ? ");
            params.add(trangThai);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (hgd.MaPhong LIKE ? OR nk.HoTen LIKE ? OR CAST(hd.MaHD AS VARCHAR(20)) = ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(keyword.trim());
        }

        sql.append(" ORDER BY hd.Nam DESC, hd.Thang DESC, hgd.MaPhong ASC ");

        List<HoaDonSummary> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapSummary(rs));
                }
            }
        }
        return result;
    }

    public List<HoaDonSummary> findUnpaidOrOverdueInvoices(Integer nam, boolean onlyOverdue, String keyword)
            throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_INVOICE_SELECT)
                .append(" WHERE hd.TrangThai IN (N'Chưa thanh toán', N'Thanh toán một phần', N'Quá hạn') ")
                .append("   AND (hd.TongTien - COALESCE(tt.DaThanhToan, 0)) > 0 ");
        List<Object> params = new ArrayList<>();

        if (nam != null) {
            sql.append(" AND hd.Nam = ? ");
            params.add(nam);
        }
        if (onlyOverdue) {
            sql.append(" AND (hd.TrangThai = N'Quá hạn' OR hd.HanChot < CAST(GETDATE() AS DATE)) ");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (hgd.MaPhong LIKE ? OR nk.HoTen LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY hd.HanChot ASC, hgd.MaPhong ASC ");

        List<HoaDonSummary> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapSummary(rs));
                }
            }
        }
        return result;
    }

    public List<ChiTietHoaDonItem> findInvoiceDetails(int maHD) throws SQLException {
        String sql = """
                SELECT ct.MaCTHD,
                       ct.MaHD,
                       ct.MaKhoanThu,
                       kt.TenKhoanThu,
                       kt.DonViTinh,
                       ct.SoLuong,
                       ct.DonGiaApDung,
                       ct.ThanhTien
                FROM ChiTietHoaDon ct
                INNER JOIN DanhMucKhoanThu kt ON ct.MaKhoanThu = kt.MaKhoanThu
                WHERE ct.MaHD = ?
                ORDER BY ct.MaCTHD ASC
                """;
        List<ChiTietHoaDonItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDonItem item = new ChiTietHoaDonItem();
                    item.setMaCTHD(rs.getInt("MaCTHD"));
                    item.setMaHD(rs.getInt("MaHD"));
                    item.setMaKhoanThu(rs.getInt("MaKhoanThu"));
                    item.setTenKhoanThu(rs.getString("TenKhoanThu"));
                    item.setDonViTinh(rs.getString("DonViTinh"));
                    item.setSoLuong(rs.getBigDecimal("SoLuong"));
                    item.setDonGiaApDung(rs.getBigDecimal("DonGiaApDung"));
                    item.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private HoaDonSummary mapSummary(ResultSet rs) throws SQLException {
        HoaDonSummary item = new HoaDonSummary();
        item.setMaHD(rs.getInt("MaHD"));
        item.setMaHo(rs.getInt("MaHo"));
        item.setMaPhong(rs.getString("MaPhong"));
        item.setTenChuHo(rs.getString("TenChuHo"));
        item.setSoDienThoai(rs.getString("SoDienThoai"));
        item.setThang(rs.getInt("Thang"));
        item.setNam(rs.getInt("Nam"));
        item.setTongTien(rs.getBigDecimal("TongTien"));
        item.setDaThanhToan(rs.getBigDecimal("DaThanhToan"));
        item.setConNo(rs.getBigDecimal("ConNo"));
        item.setTrangThai(rs.getString("TrangThai"));

        Date hanChot = rs.getDate("HanChot");
        if (hanChot != null) {
            item.setHanChot(hanChot.toLocalDate());
        }
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        if (ngayTao != null) {
            item.setNgayTao(ngayTao.toLocalDateTime());
        }
        return item;
    }
}

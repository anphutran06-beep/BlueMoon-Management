package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.HoaDonSummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    // ==================== PHẦN BỔ SUNG CHO FT-04 (SINH HÓA ĐƠN) ====================

    public boolean existsByHoAndKy(int maHo, int thang, int nam) throws SQLException {
        String sql = "SELECT 1 FROM HoaDon WHERE MaHo = ? AND Thang = ? AND Nam = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHo);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public HoaDonSummary findByHoAndKy(int maHo, int thang, int nam) throws SQLException {
        String sql = BASE_INVOICE_SELECT + " WHERE hd.MaHo = ? AND hd.Thang = ? AND hd.Nam = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHo);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSummary(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tạo mới hóa đơn (OUTPUT INSERTED.MaHD) hoặc cập nhật lại hóa đơn đang ở trạng thái
     * 'Chưa thanh toán' cùng toàn bộ ChiTietHoaDon trong một transaction.
     *
     * @return MaHD của hóa đơn vừa tạo hoặc cập nhật.
     */
    public int saveOrUpdateHoaDon(
            int maHo, int thang, int nam, LocalDate hanChot, List<ChiTietHoaDonItem> chiTietItems)
            throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int maHD = saveOrUpdateHoaDon(conn, maHo, thang, nam, hanChot, chiTietItems);
                conn.commit();
                return maHD;
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (ex instanceof RuntimeException runEx) {
                    throw runEx;
                }
                throw new SQLException(ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Phiên bản dùng chung Connection để gộp vào transaction lớn hơn (ví dụ lưu chỉ số + sinh hóa đơn).
     */
    public int saveOrUpdateHoaDon(
            Connection conn, int maHo, int thang, int nam, LocalDate hanChot, List<ChiTietHoaDonItem> chiTietItems)
            throws SQLException {
        if (maHo <= 0) {
            throw new IllegalArgumentException("Mã hộ gia đình không hợp lệ.");
        }
        if (thang < 1 || thang > 12 || nam < 2000) {
            throw new IllegalArgumentException("Kỳ hóa đơn (Tháng/Năm) không hợp lệ.");
        }
        if (hanChot == null) {
            throw new IllegalArgumentException("Hạn chót thanh toán không được để trống.");
        }
        if (chiTietItems == null || chiTietItems.isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn phải có ít nhất một khoản thu chi tiết.");
        }

        Set<Integer> seenKhoanThu = new HashSet<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietHoaDonItem item : chiTietItems) {
            if (item == null || item.getMaKhoanThu() <= 0) {
                throw new IllegalArgumentException("Khoản thu chi tiết không hợp lệ.");
            }
            if (!seenKhoanThu.add(item.getMaKhoanThu())) {
                throw new IllegalArgumentException("Trùng khoản thu #" + item.getMaKhoanThu() + " trong cùng hóa đơn.");
            }
            BigDecimal soLuong = item.getSoLuong() != null ? item.getSoLuong() : BigDecimal.ZERO;
            BigDecimal donGia = item.getDonGiaApDung() != null ? item.getDonGiaApDung() : BigDecimal.ZERO;
            if (soLuong.compareTo(BigDecimal.ZERO) < 0 || donGia.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Số lượng và đơn giá áp dụng phải >= 0.");
            }
            BigDecimal thanhTien = item.getThanhTien() != null
                    ? item.getThanhTien().setScale(2, RoundingMode.HALF_UP)
                    : soLuong.multiply(donGia).setScale(2, RoundingMode.HALF_UP);
            if (thanhTien.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Thành tiền không được âm.");
            }
            item.setSoLuong(soLuong.setScale(3, RoundingMode.HALF_UP));
            item.setDonGiaApDung(donGia.setScale(2, RoundingMode.HALF_UP));
            item.setThanhTien(thanhTien);
            tongTien = tongTien.add(thanhTien);
        }
        tongTien = tongTien.setScale(2, RoundingMode.HALF_UP);

        String findExistingSql = "SELECT MaHD, TrangThai FROM HoaDon WHERE MaHo = ? AND Thang = ? AND Nam = ?";
        String checkPaidSql = "SELECT 1 FROM ThanhToan WHERE MaHD = ? AND TrangThai = N'Thành công'";
        String insertHoaDonSql = """
                INSERT INTO HoaDon (MaHo, Thang, Nam, TongTien, TrangThai, HanChot)
                OUTPUT INSERTED.MaHD
                VALUES (?, ?, ?, ?, N'Chưa thanh toán', ?)
                """;
        String deleteDetailsSql = "DELETE FROM ChiTietHoaDon WHERE MaHD = ?";
        String updateHoaDonSql = "UPDATE HoaDon SET TongTien = ?, HanChot = ? WHERE MaHD = ?";
        String insertDetailSql = """
                INSERT INTO ChiTietHoaDon (MaHD, MaKhoanThu, SoLuong, DonGiaApDung, ThanhTien)
                VALUES (?, ?, ?, ?, ?)
                """;

        Integer existingMaHD = null;
        String existingStatus = null;
        try (PreparedStatement ps = conn.prepareStatement(findExistingSql)) {
            ps.setInt(1, maHo);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existingMaHD = rs.getInt("MaHD");
                    existingStatus = rs.getString("TrangThai");
                }
            }
        }

        int maHD;
        if (existingMaHD == null) {
            try (PreparedStatement ps = conn.prepareStatement(insertHoaDonSql)) {
                ps.setInt(1, maHo);
                ps.setInt(2, thang);
                ps.setInt(3, nam);
                ps.setBigDecimal(4, tongTien);
                ps.setDate(5, Date.valueOf(hanChot));
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không lấy được MaHD sau khi tạo hóa đơn.");
                    }
                    maHD = rs.getInt(1);
                }
            }
        } else {
            if (!"Chưa thanh toán".equals(existingStatus)) {
                throw new IllegalStateException(
                        "Hóa đơn #" + existingMaHD + " kỳ " + String.format("%02d/%d", thang, nam)
                                + " đang ở trạng thái '" + existingStatus + "', không thể tạo lại.");
            }
            try (PreparedStatement ps = conn.prepareStatement(checkPaidSql)) {
                ps.setInt(1, existingMaHD);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException(
                                "Hóa đơn #" + existingMaHD + " đã có giao dịch thanh toán thành công, không thể ghi đè.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteDetailsSql)) {
                ps.setInt(1, existingMaHD);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateHoaDonSql)) {
                ps.setBigDecimal(1, tongTien);
                ps.setDate(2, Date.valueOf(hanChot));
                ps.setInt(3, existingMaHD);
                ps.executeUpdate();
            }
            maHD = existingMaHD;
        }

        try (PreparedStatement ps = conn.prepareStatement(insertDetailSql)) {
            for (ChiTietHoaDonItem item : chiTietItems) {
                ps.setInt(1, maHD);
                ps.setInt(2, item.getMaKhoanThu());
                ps.setBigDecimal(3, item.getSoLuong());
                ps.setBigDecimal(4, item.getDonGiaApDung());
                ps.setBigDecimal(5, item.getThanhTien());
                ps.addBatch();
                item.setMaHD(maHD);
            }
            ps.executeBatch();
        }

        return maHD;
    }
}

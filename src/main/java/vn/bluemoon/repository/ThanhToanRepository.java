package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.DoanhThuThang;
import vn.bluemoon.model.ThanhToanRecord;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThanhToanRepository {

    public List<ThanhToanRecord> findByInvoice(int maHD) throws SQLException {
        String sql = """
                SELECT MaThanhToan, MaHD, SoTien, HinhThuc, NgayThanhToan, MaGiaoDich, TrangThai
                FROM ThanhToan
                WHERE MaHD = ?
                ORDER BY NgayThanhToan DESC, MaThanhToan DESC
                """;
        List<ThanhToanRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThanhToanRecord rec = new ThanhToanRecord();
                    rec.setMaThanhToan(rs.getInt("MaThanhToan"));
                    rec.setMaHD(rs.getInt("MaHD"));
                    rec.setSoTien(rs.getBigDecimal("SoTien"));
                    rec.setHinhThuc(rs.getString("HinhThuc"));
                    Timestamp ts = rs.getTimestamp("NgayThanhToan");
                    if (ts != null) {
                        rec.setNgayThanhToan(ts.toLocalDateTime());
                    }
                    rec.setMaGiaoDich(rs.getString("MaGiaoDich"));
                    rec.setTrangThai(rs.getString("TrangThai"));
                    list.add(rec);
                }
            }
        }
        return list;
    }

    public ThanhToanRecord recordPaymentAndUpdateInvoice(
            int maHD, BigDecimal soTien, String hinhThuc, String maGiaoDich) throws SQLException {

        String lockInvoiceSql = "SELECT TongTien, TrangThai FROM HoaDon WHERE MaHD = ?";
        String insertPaymentSql = """
                INSERT INTO ThanhToan (MaHD, SoTien, HinhThuc, MaGiaoDich, TrangThai)
                VALUES (?, ?, ?, ?, N'Thành công')
                """;
        String sumPaidSql = """
                SELECT COALESCE(SUM(SoTien), 0) AS DaThu
                FROM ThanhToan
                WHERE MaHD = ? AND TrangThai = N'Thành công'
                """;
        String updateInvoiceSql = "UPDATE HoaDon SET TrangThai = ? WHERE MaHD = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal tongTien;
                String currentStatus;
                try (PreparedStatement ps = conn.prepareStatement(lockInvoiceSql)) {
                    ps.setInt(1, maHD);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy hóa đơn #" + maHD);
                        }
                        tongTien = rs.getBigDecimal("TongTien");
                        currentStatus = rs.getString("TrangThai");
                    }
                }

                if ("Đã hủy".equals(currentStatus)) {
                    throw new IllegalStateException("Hóa đơn đã bị hủy, không thể thu tiền.");
                }
                if ("Đã thanh toán".equals(currentStatus)) {
                    throw new IllegalStateException("Hóa đơn này đã được thanh toán đủ.");
                }

                BigDecimal daThuTruoc = BigDecimal.ZERO;
                try (PreparedStatement ps = conn.prepareStatement(sumPaidSql)) {
                    ps.setInt(1, maHD);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            daThuTruoc = rs.getBigDecimal("DaThu");
                        }
                    }
                }

                BigDecimal conNo = tongTien.subtract(daThuTruoc);
                if (soTien.compareTo(conNo) > 0) {
                    throw new IllegalArgumentException(
                            "Số tiền thu (" + soTien + ") vượt quá số tiền còn nợ (" + conNo + ").");
                }

                int generatedId = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertPaymentSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, maHD);
                    ps.setBigDecimal(2, soTien);
                    ps.setString(3, hinhThuc);
                    if (maGiaoDich == null || maGiaoDich.isBlank()) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, maGiaoDich.trim());
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        }
                    }
                }

                BigDecimal tongDaThu = daThuTruoc.add(soTien);
                String newStatus = tongDaThu.compareTo(tongTien) >= 0
                        ? "Đã thanh toán"
                        : "Thanh toán một phần";

                try (PreparedStatement ps = conn.prepareStatement(updateInvoiceSql)) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, maHD);
                    ps.executeUpdate();
                }

                conn.commit();

                ThanhToanRecord created = new ThanhToanRecord();
                created.setMaThanhToan(generatedId);
                created.setMaHD(maHD);
                created.setSoTien(soTien);
                created.setHinhThuc(hinhThuc);
                created.setMaGiaoDich(maGiaoDich);
                created.setTrangThai("Thành công");
                created.setNgayThanhToan(java.time.LocalDateTime.now());
                return created;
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

    public List<DoanhThuThang> findRevenueByMonth(int nam) throws SQLException {
        String sql = """
                SELECT MONTH(NgayThanhToan) AS Thang,
                       SUM(CASE WHEN HinhThuc = N'Tiền mặt' THEN SoTien ELSE 0 END) AS TienMat,
                       SUM(CASE WHEN HinhThuc = N'Chuyển khoản' THEN SoTien ELSE 0 END) AS ChuyenKhoan,
                       COUNT(*) AS SoGiaoDich
                FROM ThanhToan
                WHERE TrangThai = N'Thành công'
                  AND YEAR(NgayThanhToan) = ?
                GROUP BY MONTH(NgayThanhToan)
                ORDER BY MONTH(NgayThanhToan)
                """;
        Map<Integer, DoanhThuThang> byMonth = new HashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int thang = rs.getInt("Thang");
                    BigDecimal tienMat = rs.getBigDecimal("TienMat");
                    BigDecimal chuyenKhoan = rs.getBigDecimal("ChuyenKhoan");
                    int count = rs.getInt("SoGiaoDich");
                    byMonth.put(thang, new DoanhThuThang(thang, nam, tienMat, chuyenKhoan, count));
                }
            }
        }

        List<DoanhThuThang> fullYear = new ArrayList<>(12);
        for (int m = 1; m <= 12; m++) {
            fullYear.add(byMonth.getOrDefault(m,
                    new DoanhThuThang(m, nam, BigDecimal.ZERO, BigDecimal.ZERO, 0)));
        }
        return fullYear;
    }
}

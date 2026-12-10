package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.LichSuDonGia;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn và cập nhật lịch sử đơn giá theo mốc thời gian (FT-02 & FT-04).
 */
public class LichSuDonGiaRepository {

    public List<LichSuDonGia> findByMaKhoanThu(int maKhoanThu) throws SQLException {
        String sql = """
                SELECT MaLichSu, MaKhoanThu, DonGia, NgayApDung, NgayKetThuc
                FROM LichSuDonGia
                WHERE MaKhoanThu = ?
                ORDER BY NgayApDung DESC, MaLichSu DESC
                """;
        List<LichSuDonGia> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhoanThu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public LichSuDonGia findEffectivePrice(int maKhoanThu, LocalDate targetDate) throws SQLException {
        LocalDate effectiveDate = (targetDate != null) ? targetDate : LocalDate.now();
        String sql = """
                SELECT TOP 1 MaLichSu, MaKhoanThu, DonGia, NgayApDung, NgayKetThuc
                FROM LichSuDonGia
                WHERE MaKhoanThu = ?
                  AND NgayApDung <= ?
                  AND (NgayKetThuc IS NULL OR NgayKetThuc >= ?)
                ORDER BY NgayApDung DESC, MaLichSu DESC
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            Date sqlDate = Date.valueOf(effectiveDate);
            ps.setInt(1, maKhoanThu);
            ps.setDate(2, sqlDate);
            ps.setDate(3, sqlDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Map<Integer, LichSuDonGia> findEffectivePricesOnDate(LocalDate targetDate) throws SQLException {
        LocalDate effectiveDate = (targetDate != null) ? targetDate : LocalDate.now();
        String sql = """
                SELECT ls.MaLichSu, ls.MaKhoanThu, ls.DonGia, ls.NgayApDung, ls.NgayKetThuc
                FROM DanhMucKhoanThu kt
                CROSS APPLY (
                    SELECT TOP 1 MaLichSu, MaKhoanThu, DonGia, NgayApDung, NgayKetThuc
                    FROM LichSuDonGia
                    WHERE MaKhoanThu = kt.MaKhoanThu
                      AND NgayApDung <= ?
                      AND (NgayKetThuc IS NULL OR NgayKetThuc >= ?)
                    ORDER BY NgayApDung DESC, MaLichSu DESC
                ) ls
                """;
        Map<Integer, LichSuDonGia> map = new HashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            Date sqlDate = Date.valueOf(effectiveDate);
            ps.setDate(1, sqlDate);
            ps.setDate(2, sqlDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LichSuDonGia item = mapRow(rs);
                    map.put(item.getMaKhoanThu(), item);
                }
            }
        }
        return map;
    }

    public LichSuDonGia findCurrentOpenPrice(int maKhoanThu) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return findCurrentOpenPrice(conn, maKhoanThu);
        }
    }

    private LichSuDonGia findCurrentOpenPrice(Connection conn, int maKhoanThu) throws SQLException {
        String sql = """
                SELECT TOP 1 MaLichSu, MaKhoanThu, DonGia, NgayApDung, NgayKetThuc
                FROM LichSuDonGia
                WHERE MaKhoanThu = ?
                  AND NgayKetThuc IS NULL
                ORDER BY NgayApDung DESC, MaLichSu DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhoanThu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Cập nhật đơn giá mới theo transaction (SCD Type 2):
     * đóng bản ghi đang hiệu lực (NgayKetThuc IS NULL) thành ngayApDungMoi.minusDays(1),
     * sau đó thêm bản ghi mới với NgayKetThuc = NULL.
     */
    public LichSuDonGia updateDonGiaMoi(int maKhoanThu, BigDecimal donGiaMoi, LocalDate ngayApDungMoi)
            throws SQLException {
        if (donGiaMoi == null || donGiaMoi.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá mới phải lớn hơn hoặc bằng 0.");
        }
        if (ngayApDungMoi == null) {
            throw new IllegalArgumentException("Ngày áp dụng mới không được để trống.");
        }

        String checkFeeSql = "SELECT 1 FROM DanhMucKhoanThu WHERE MaKhoanThu = ?";
        String latestDateSql = "SELECT MAX(NgayApDung) AS MaxNgayApDung FROM LichSuDonGia WHERE MaKhoanThu = ?";
        String closeOldSql = "UPDATE LichSuDonGia SET NgayKetThuc = ? WHERE MaLichSu = ?";
        String insertNewSql = """
                INSERT INTO LichSuDonGia (MaKhoanThu, DonGia, NgayApDung, NgayKetThuc)
                OUTPUT INSERTED.MaLichSu
                VALUES (?, ?, ?, NULL)
                """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(checkFeeSql)) {
                    ps.setInt(1, maKhoanThu);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy khoản thu #" + maKhoanThu);
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(latestDateSql)) {
                    ps.setInt(1, maKhoanThu);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Date maxDateSql = rs.getDate("MaxNgayApDung");
                            if (maxDateSql != null) {
                                LocalDate maxNgayApDung = maxDateSql.toLocalDate();
                                if (!ngayApDungMoi.isAfter(maxNgayApDung)) {
                                    throw new IllegalArgumentException(
                                            "Ngày áp dụng mới (" + ngayApDungMoi
                                                    + ") phải sau ngày áp dụng gần nhất (" + maxNgayApDung + ").");
                                }
                            }
                        }
                    }
                }

                LichSuDonGia currentOpen = findCurrentOpenPrice(conn, maKhoanThu);
                if (currentOpen != null) {
                    LocalDate ngayKetThucCu = ngayApDungMoi.minusDays(1);
                    if (ngayKetThucCu.isBefore(currentOpen.getNgayApDung())) {
                        throw new IllegalArgumentException(
                                "Ngày kết thúc đơn giá cũ (" + ngayKetThucCu
                                        + ") không thể nhỏ hơn ngày áp dụng (" + currentOpen.getNgayApDung() + ").");
                    }
                    try (PreparedStatement ps = conn.prepareStatement(closeOldSql)) {
                        ps.setDate(1, Date.valueOf(ngayKetThucCu));
                        ps.setInt(2, currentOpen.getMaLichSu());
                        ps.executeUpdate();
                    }
                }

                int newMaLichSu = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertNewSql)) {
                    ps.setInt(1, maKhoanThu);
                    ps.setBigDecimal(2, donGiaMoi);
                    ps.setDate(3, Date.valueOf(ngayApDungMoi));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            newMaLichSu = rs.getInt(1);
                        }
                    }
                }

                conn.commit();
                return new LichSuDonGia(newMaLichSu, maKhoanThu, donGiaMoi, ngayApDungMoi, null);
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

    private LichSuDonGia mapRow(ResultSet rs) throws SQLException {
        Date ngayApDungSql = rs.getDate("NgayApDung");
        Date ngayKetThucSql = rs.getDate("NgayKetThuc");
        return new LichSuDonGia(
                rs.getInt("MaLichSu"),
                rs.getInt("MaKhoanThu"),
                rs.getBigDecimal("DonGia"),
                ngayApDungSql != null ? ngayApDungSql.toLocalDate() : null,
                ngayKetThucSql != null ? ngayKetThucSql.toLocalDate() : null
        );
    }
}

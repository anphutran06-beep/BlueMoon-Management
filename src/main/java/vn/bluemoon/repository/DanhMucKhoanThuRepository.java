package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.DanhMucKhoanThu;
import vn.bluemoon.model.KhoanThuHienHanhDTO;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn và cập nhật bảng DanhMucKhoanThu (FT-02).
 */
public class DanhMucKhoanThuRepository {

    public List<KhoanThuHienHanhDTO> findAllWithCurrentPrice() throws SQLException {
        return findWithCurrentPrice(null, null, null, LocalDate.now());
    }

    public List<KhoanThuHienHanhDTO> findWithCurrentPrice(String keyword, String loaiPhi, Boolean trangThai)
            throws SQLException {
        return findWithCurrentPrice(keyword, loaiPhi, trangThai, LocalDate.now());
    }

    public List<KhoanThuHienHanhDTO> findWithCurrentPrice(
            String keyword, String loaiPhi, Boolean trangThai, LocalDate targetDate) throws SQLException {
        LocalDate effectiveDate = (targetDate != null) ? targetDate : LocalDate.now();
        StringBuilder sql = new StringBuilder("""
                SELECT kt.MaKhoanThu,
                       kt.TenKhoanThu,
                       kt.DonViTinh,
                       kt.LoaiPhi,
                       kt.BatBuoc,
                       kt.TrangThai,
                       ls.DonGia AS DonGiaHienTai,
                       ls.NgayApDung AS NgayApDungHienTai
                FROM DanhMucKhoanThu kt
                OUTER APPLY (
                    SELECT TOP 1 DonGia, NgayApDung
                    FROM LichSuDonGia
                    WHERE MaKhoanThu = kt.MaKhoanThu
                      AND NgayApDung <= ?
                      AND (NgayKetThuc IS NULL OR NgayKetThuc >= ?)
                    ORDER BY NgayApDung DESC, MaLichSu DESC
                ) ls
                WHERE 1=1
                """);

        List<Object> params = new ArrayList<>();
        Date sqlTargetDate = Date.valueOf(effectiveDate);
        params.add(sqlTargetDate);
        params.add(sqlTargetDate);

        String kw = (keyword == null) ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append(" AND (kt.TenKhoanThu LIKE ? OR kt.DonViTinh LIKE ?)");
            String like = "%" + kw + "%";
            params.add(like);
            params.add(like);
        }

        if (loaiPhi != null && !loaiPhi.isBlank() && !"Tất cả".equalsIgnoreCase(loaiPhi.trim())) {
            sql.append(" AND kt.LoaiPhi = ?");
            params.add(loaiPhi.trim());
        }

        if (trangThai != null) {
            sql.append(" AND kt.TrangThai = ?");
            params.add(trangThai);
        }

        sql.append(" ORDER BY kt.TrangThai DESC, kt.MaKhoanThu ASC");

        List<KhoanThuHienHanhDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapCurrentPriceRow(rs));
                }
            }
        }
        return list;
    }

    public DanhMucKhoanThu findById(int maKhoanThu) throws SQLException {
        String sql = """
                SELECT MaKhoanThu, TenKhoanThu, DonViTinh, LoaiPhi, BatBuoc, TrangThai
                FROM DanhMucKhoanThu
                WHERE MaKhoanThu = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhoanThu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEntityRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByTenKhoanThu(String tenKhoanThu, Integer excludeMaKhoanThu) throws SQLException {
        if (tenKhoanThu == null || tenKhoanThu.isBlank()) {
            return false;
        }
        StringBuilder sql = new StringBuilder("SELECT 1 FROM DanhMucKhoanThu WHERE TenKhoanThu = ?");
        if (excludeMaKhoanThu != null) {
            sql.append(" AND MaKhoanThu <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, tenKhoanThu.trim());
            if (excludeMaKhoanThu != null) {
                ps.setInt(2, excludeMaKhoanThu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(DanhMucKhoanThu khoanThu) throws SQLException {
        String sql = """
                INSERT INTO DanhMucKhoanThu (TenKhoanThu, DonViTinh, LoaiPhi, BatBuoc, TrangThai)
                OUTPUT INSERTED.MaKhoanThu
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, khoanThu.getTenKhoanThu().trim());
            ps.setString(2, khoanThu.getDonViTinh().trim());
            ps.setString(3, khoanThu.getLoaiPhi().trim());
            ps.setBoolean(4, khoanThu.isBatBuoc());
            ps.setBoolean(5, khoanThu.isTrangThai());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    khoanThu.setMaKhoanThu(id);
                    return id;
                }
            }
        }
        throw new SQLException("Không thể tạo khoản thu mới.");
    }

    public int insertWithInitialPrice(DanhMucKhoanThu khoanThu, BigDecimal donGiaBanDau, LocalDate ngayApDung)
            throws SQLException {
        if (donGiaBanDau == null || donGiaBanDau.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá ban đầu phải lớn hơn hoặc bằng 0.");
        }
        LocalDate effectiveDate = (ngayApDung != null) ? ngayApDung : LocalDate.now();

        String insertFeeSql = """
                INSERT INTO DanhMucKhoanThu (TenKhoanThu, DonViTinh, LoaiPhi, BatBuoc, TrangThai)
                OUTPUT INSERTED.MaKhoanThu
                VALUES (?, ?, ?, ?, ?)
                """;
        String insertPriceSql = """
                INSERT INTO LichSuDonGia (MaKhoanThu, DonGia, NgayApDung, NgayKetThuc)
                VALUES (?, ?, ?, NULL)
                """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newMaKhoanThu = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertFeeSql)) {
                    ps.setString(1, khoanThu.getTenKhoanThu().trim());
                    ps.setString(2, khoanThu.getDonViTinh().trim());
                    ps.setString(3, khoanThu.getLoaiPhi().trim());
                    ps.setBoolean(4, khoanThu.isBatBuoc());
                    ps.setBoolean(5, khoanThu.isTrangThai());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            newMaKhoanThu = rs.getInt(1);
                        }
                    }
                }
                if (newMaKhoanThu <= 0) {
                    throw new SQLException("Không lấy được MaKhoanThu vừa thêm.");
                }

                try (PreparedStatement ps = conn.prepareStatement(insertPriceSql)) {
                    ps.setInt(1, newMaKhoanThu);
                    ps.setBigDecimal(2, donGiaBanDau);
                    ps.setDate(3, Date.valueOf(effectiveDate));
                    ps.executeUpdate();
                }

                conn.commit();
                khoanThu.setMaKhoanThu(newMaKhoanThu);
                return newMaKhoanThu;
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

    public void update(DanhMucKhoanThu khoanThu) throws SQLException {
        String sql = """
                UPDATE DanhMucKhoanThu
                SET TenKhoanThu = ?,
                    DonViTinh = ?,
                    LoaiPhi = ?,
                    BatBuoc = ?,
                    TrangThai = ?
                WHERE MaKhoanThu = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, khoanThu.getTenKhoanThu().trim());
            ps.setString(2, khoanThu.getDonViTinh().trim());
            ps.setString(3, khoanThu.getLoaiPhi().trim());
            ps.setBoolean(4, khoanThu.isBatBuoc());
            ps.setBoolean(5, khoanThu.isTrangThai());
            ps.setInt(6, khoanThu.getMaKhoanThu());
            ps.executeUpdate();
        }
    }

    public boolean isUsedInChiTietHoaDon(int maKhoanThu) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return isUsedInChiTietHoaDon(conn, maKhoanThu);
        }
    }

    private boolean isUsedInChiTietHoaDon(Connection conn, int maKhoanThu) throws SQLException {
        String sql = "SELECT 1 FROM ChiTietHoaDon WHERE MaKhoanThu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhoanThu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void deactivate(int maKhoanThu) throws SQLException {
        updateTrangThai(maKhoanThu, false);
    }

    public void updateTrangThai(int maKhoanThu, boolean trangThai) throws SQLException {
        String sql = "UPDATE DanhMucKhoanThu SET TrangThai = ? WHERE MaKhoanThu = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setInt(2, maKhoanThu);
            ps.executeUpdate();
        }
    }

    /**
     * Nếu khoản thu đã phát sinh trong ChiTietHoaDon thì vô hiệu hóa mềm (TrangThai = 0),
     * ngược lại xóa cứng khỏi LichSuDonGia và DanhMucKhoanThu trong cùng transaction.
     *
     * @return true nếu đã xóa cứng, false nếu chỉ vô hiệu hóa mềm.
     */
    public boolean deleteOrDeactivate(int maKhoanThu) throws SQLException {
        String softDeleteSql = "UPDATE DanhMucKhoanThu SET TrangThai = 0 WHERE MaKhoanThu = ?";
        String deletePriceSql = "DELETE FROM LichSuDonGia WHERE MaKhoanThu = ?";
        String deleteFeeSql = "DELETE FROM DanhMucKhoanThu WHERE MaKhoanThu = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (isUsedInChiTietHoaDon(conn, maKhoanThu)) {
                    try (PreparedStatement ps = conn.prepareStatement(softDeleteSql)) {
                        ps.setInt(1, maKhoanThu);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement(deletePriceSql)) {
                    ps.setInt(1, maKhoanThu);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(deleteFeeSql)) {
                    ps.setInt(1, maKhoanThu);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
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

    private DanhMucKhoanThu mapEntityRow(ResultSet rs) throws SQLException {
        return new DanhMucKhoanThu(
                rs.getInt("MaKhoanThu"),
                rs.getString("TenKhoanThu"),
                rs.getString("DonViTinh"),
                rs.getString("LoaiPhi"),
                rs.getBoolean("BatBuoc"),
                rs.getBoolean("TrangThai")
        );
    }

    private KhoanThuHienHanhDTO mapCurrentPriceRow(ResultSet rs) throws SQLException {
        KhoanThuHienHanhDTO dto = new KhoanThuHienHanhDTO();
        dto.setMaKhoanThu(rs.getInt("MaKhoanThu"));
        dto.setTenKhoanThu(rs.getString("TenKhoanThu"));
        dto.setDonViTinh(rs.getString("DonViTinh"));
        dto.setLoaiPhi(rs.getString("LoaiPhi"));
        dto.setBatBuoc(rs.getBoolean("BatBuoc"));
        dto.setTrangThai(rs.getBoolean("TrangThai"));
        dto.setDonGiaHienTai(rs.getBigDecimal("DonGiaHienTai"));

        Date ngayApDung = rs.getDate("NgayApDungHienTai");
        dto.setNgayApDungHienTai(ngayApDung != null ? ngayApDung.toLocalDate() : null);
        return dto;
    }
}

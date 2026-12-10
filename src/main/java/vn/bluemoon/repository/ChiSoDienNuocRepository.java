package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.ChiSoDienNuocDTO;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn và cập nhật chỉ số điện nước theo kỳ (FT-04).
 */
public class ChiSoDienNuocRepository {

    /**
     * Lấy danh sách chỉ số đã ghi nhận trong kỳ (Thang, Nam),
     * JOIN với Phong và HoGiaDinh đang ở (TrangThaiHo = N'Đang ở').
     */
    public List<ChiSoDienNuocDTO> findByKy(int thang, int nam) throws SQLException {
        String sql = """
                SELECT cs.MaChiSo,
                       cs.MaPhong,
                       cs.Thang,
                       cs.Nam,
                       cs.DienCu,
                       cs.DienMoi,
                       cs.NuocCu,
                       cs.NuocMoi,
                       cs.NgayChot,
                       p.DienTich,
                       p.TrangThai AS TrangThaiPhong,
                       hgd.MaHo,
                       nk.HoTen AS TenChuHo,
                       hd.MaHD,
                       hd.TrangThai AS TrangThaiHoaDon
                FROM ChiSoDienNuoc cs
                INNER JOIN Phong p ON cs.MaPhong = p.MaPhong
                LEFT JOIN HoGiaDinh hgd ON p.MaPhong = hgd.MaPhong AND hgd.TrangThaiHo = N'Đang ở'
                LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
                LEFT JOIN HoaDon hd ON hgd.MaHo = hd.MaHo AND hd.Thang = cs.Thang AND hd.Nam = cs.Nam
                WHERE cs.Thang = ? AND cs.Nam = ?
                ORDER BY p.Tang ASC, p.MaPhong ASC
                """;
        List<ChiSoDienNuocDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFullRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lấy bảng theo dõi chốt chỉ số của toàn bộ các hộ đang ở trong kỳ (Thang, Nam).
     * Nếu phòng chưa có bản ghi chỉ số kỳ này, tự động lấy DienMoi/NuocMoi kỳ liền trước làm DienCu/NuocCu.
     */
    public List<ChiSoDienNuocDTO> findBangChotByKy(int thang, int nam) throws SQLException {
        String sql = """
                SELECT COALESCE(cs.MaChiSo, 0) AS MaChiSo,
                       p.MaPhong,
                       ? AS Thang,
                       ? AS Nam,
                       COALESCE(cs.DienCu, prev.DienMoi, 0) AS DienCu,
                       COALESCE(cs.DienMoi, prev.DienMoi, 0) AS DienMoi,
                       COALESCE(cs.NuocCu, prev.NuocMoi, 0) AS NuocCu,
                       COALESCE(cs.NuocMoi, prev.NuocMoi, 0) AS NuocMoi,
                       cs.NgayChot,
                       p.DienTich,
                       p.TrangThai AS TrangThaiPhong,
                       hgd.MaHo,
                       nk.HoTen AS TenChuHo,
                       hd.MaHD,
                       hd.TrangThai AS TrangThaiHoaDon
                FROM Phong p
                INNER JOIN HoGiaDinh hgd ON p.MaPhong = hgd.MaPhong AND hgd.TrangThaiHo = N'Đang ở'
                LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
                LEFT JOIN ChiSoDienNuoc cs ON p.MaPhong = cs.MaPhong AND cs.Thang = ? AND cs.Nam = ?
                OUTER APPLY (
                    SELECT TOP 1 DienMoi, NuocMoi
                    FROM ChiSoDienNuoc prevCs
                    WHERE prevCs.MaPhong = p.MaPhong
                      AND (prevCs.Nam < ? OR (prevCs.Nam = ? AND prevCs.Thang < ?))
                    ORDER BY prevCs.Nam DESC, prevCs.Thang DESC
                ) prev
                LEFT JOIN HoaDon hd ON hgd.MaHo = hd.MaHo AND hd.Thang = ? AND hd.Nam = ?
                ORDER BY p.Tang ASC, p.MaPhong ASC
                """;
        List<ChiSoDienNuocDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            ps.setInt(3, thang);
            ps.setInt(4, nam);
            ps.setInt(5, nam);
            ps.setInt(6, nam);
            ps.setInt(7, thang);
            ps.setInt(8, thang);
            ps.setInt(9, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFullRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lấy chỉ số kỳ liền trước (hoặc kỳ gần nhất trước Thang/Nam) của một phòng
     * để tự động điền DienCu và NuocCu.
     */
    public ChiSoDienNuocDTO findPreviousChiSo(String maPhong, int thang, int nam) throws SQLException {
        String sql = """
                SELECT TOP 1 MaChiSo, MaPhong, Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, NgayChot
                FROM ChiSoDienNuoc
                WHERE MaPhong = ?
                  AND (Nam < ? OR (Nam = ? AND Thang < ?))
                ORDER BY Nam DESC, Thang DESC
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setInt(2, nam);
            ps.setInt(3, nam);
            ps.setInt(4, thang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBasicRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByPhongAndKy(String maPhong, int thang, int nam) throws SQLException {
        String sql = "SELECT 1 FROM ChiSoDienNuoc WHERE MaPhong = ? AND Thang = ? AND Nam = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public ChiSoDienNuocDTO findByPhongAndKy(String maPhong, int thang, int nam) throws SQLException {
        String sql = """
                SELECT cs.MaChiSo,
                       cs.MaPhong,
                       cs.Thang,
                       cs.Nam,
                       cs.DienCu,
                       cs.DienMoi,
                       cs.NuocCu,
                       cs.NuocMoi,
                       cs.NgayChot,
                       p.DienTich,
                       p.TrangThai AS TrangThaiPhong,
                       hgd.MaHo,
                       nk.HoTen AS TenChuHo,
                       hd.MaHD,
                       hd.TrangThai AS TrangThaiHoaDon
                FROM ChiSoDienNuoc cs
                INNER JOIN Phong p ON cs.MaPhong = p.MaPhong
                LEFT JOIN HoGiaDinh hgd ON p.MaPhong = hgd.MaPhong AND hgd.TrangThaiHo = N'Đang ở'
                LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
                LEFT JOIN HoaDon hd ON hgd.MaHo = hd.MaHo AND hd.Thang = cs.Thang AND hd.Nam = cs.Nam
                WHERE cs.MaPhong = ? AND cs.Thang = ? AND cs.Nam = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapFullRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(ChiSoDienNuocDTO cs) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId = insert(conn, cs);
                conn.commit();
                return newId;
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

    public int insert(Connection conn, ChiSoDienNuocDTO cs) throws SQLException {
        validateReadings(cs);
        String sql = """
                INSERT INTO ChiSoDienNuoc (MaPhong, Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, NgayChot)
                OUTPUT INSERTED.MaChiSo
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        LocalDate ngayChot = (cs.getNgayChot() != null) ? cs.getNgayChot() : LocalDate.now();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cs.getMaPhong().trim());
            ps.setInt(2, cs.getThang());
            ps.setInt(3, cs.getNam());
            ps.setInt(4, cs.getDienCu());
            ps.setInt(5, cs.getDienMoi());
            ps.setInt(6, cs.getNuocCu());
            ps.setInt(7, cs.getNuocMoi());
            ps.setDate(8, Date.valueOf(ngayChot));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    cs.setMaChiSo(id);
                    cs.setNgayChot(ngayChot);
                    return id;
                }
            }
        }
        throw new SQLException("Không thể lưu chỉ số điện nước mới.");
    }

    public void update(ChiSoDienNuocDTO cs) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                update(conn, cs);
                conn.commit();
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

    public void update(Connection conn, ChiSoDienNuocDTO cs) throws SQLException {
        validateReadings(cs);
        LocalDate ngayChot = (cs.getNgayChot() != null) ? cs.getNgayChot() : LocalDate.now();

        boolean byId = cs.getMaChiSo() > 0;
        String sql = byId
                ? """
                  UPDATE ChiSoDienNuoc
                  SET DienCu = ?, DienMoi = ?, NuocCu = ?, NuocMoi = ?, NgayChot = ?
                  WHERE MaChiSo = ?
                  """
                : """
                  UPDATE ChiSoDienNuoc
                  SET DienCu = ?, DienMoi = ?, NuocCu = ?, NuocMoi = ?, NgayChot = ?
                  WHERE MaPhong = ? AND Thang = ? AND Nam = ?
                  """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cs.getDienCu());
            ps.setInt(2, cs.getDienMoi());
            ps.setInt(3, cs.getNuocCu());
            ps.setInt(4, cs.getNuocMoi());
            ps.setDate(5, Date.valueOf(ngayChot));
            if (byId) {
                ps.setInt(6, cs.getMaChiSo());
            } else {
                ps.setString(6, cs.getMaPhong().trim());
                ps.setInt(7, cs.getThang());
                ps.setInt(8, cs.getNam());
            }
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Không tìm thấy bản ghi chỉ số điện nước cần cập nhật.");
            }
            cs.setNgayChot(ngayChot);
        }
    }

    private void validateReadings(ChiSoDienNuocDTO cs) {
        if (cs == null || cs.getMaPhong() == null || cs.getMaPhong().isBlank()) {
            throw new IllegalArgumentException("Mã phòng không được để trống.");
        }
        if (cs.getThang() < 1 || cs.getThang() > 12) {
            throw new IllegalArgumentException("Tháng phải nằm trong khoảng 1..12.");
        }
        if (cs.getNam() < 2000) {
            throw new IllegalArgumentException("Năm phải từ 2000 trở lên.");
        }
        if (cs.getDienCu() < 0 || cs.getDienMoi() < cs.getDienCu()) {
            throw new IllegalArgumentException("Chỉ số điện mới phải >= chỉ số điện cũ (>= 0).");
        }
        if (cs.getNuocCu() < 0 || cs.getNuocMoi() < cs.getNuocCu()) {
            throw new IllegalArgumentException("Chỉ số nước mới phải >= chỉ số nước cũ (>= 0).");
        }
    }

    private ChiSoDienNuocDTO mapBasicRow(ResultSet rs) throws SQLException {
        ChiSoDienNuocDTO cs = new ChiSoDienNuocDTO();
        cs.setMaChiSo(rs.getInt("MaChiSo"));
        cs.setMaPhong(rs.getString("MaPhong"));
        cs.setThang(rs.getInt("Thang"));
        cs.setNam(rs.getInt("Nam"));
        cs.setDienCu(rs.getInt("DienCu"));
        cs.setDienMoi(rs.getInt("DienMoi"));
        cs.setNuocCu(rs.getInt("NuocCu"));
        cs.setNuocMoi(rs.getInt("NuocMoi"));
        Date ngayChot = rs.getDate("NgayChot");
        cs.setNgayChot(ngayChot != null ? ngayChot.toLocalDate() : null);
        return cs;
    }

    private ChiSoDienNuocDTO mapFullRow(ResultSet rs) throws SQLException {
        ChiSoDienNuocDTO cs = mapBasicRow(rs);
        cs.setDienTich(rs.getBigDecimal("DienTich"));
        cs.setTrangThaiPhong(rs.getString("TrangThaiPhong"));

        int maHoVal = rs.getInt("MaHo");
        cs.setMaHo(rs.wasNull() ? null : maHoVal);
        cs.setTenChuHo(rs.getString("TenChuHo"));

        int maHdVal = rs.getInt("MaHD");
        cs.setMaHD(rs.wasNull() ? null : maHdVal);
        cs.setTrangThaiHoaDon(rs.getString("TrangThaiHoaDon"));
        return cs;
    }
}

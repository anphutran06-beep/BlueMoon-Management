package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.HoGiaDinh;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoGiaDinhRepository {

    private static final String BASE_SELECT = """
            SELECT h.MaHo,
                   h.MaPhong,
                   h.SoHoKhau,
                   h.NgayDangKy,
                   h.TrangThaiHo,
                   h.GhiChu,
                   nk.HoTen AS TenChuHo,
                   nk.SoDienThoai AS SdtChuHo
            FROM HoGiaDinh h
            LEFT JOIN NhanKhau nk
                   ON nk.MaHo = h.MaHo AND nk.LaChuHo = 1
            """;

    public List<HoGiaDinh> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY h.MaPhong ASC, h.MaHo ASC";
        List<HoGiaDinh> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<HoGiaDinh> search(String keyword, String trangThaiHo) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        String kw = (keyword == null) ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append("""
                    AND (
                        CAST(h.MaHo AS VARCHAR(20)) LIKE ?
                        OR h.MaPhong LIKE ?
                        OR h.SoHoKhau LIKE ?
                        OR nk.HoTen LIKE ?
                        OR nk.SoDienThoai LIKE ?
                    )
                    """);
            String likePattern = "%" + kw + "%";
            for (int i = 0; i < 5; i++) {
                params.add(likePattern);
            }
        }

        if (trangThaiHo != null && !trangThaiHo.isBlank() && !"Tất cả".equals(trangThaiHo)) {
            sql.append(" AND h.TrangThaiHo = ? ");
            params.add(trangThaiHo);
        }

        sql.append(" ORDER BY h.MaPhong ASC, h.MaHo ASC");

        List<HoGiaDinh> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<String> findAllMaPhong() throws SQLException {
        String sql = "SELECT MaPhong FROM Phong ORDER BY Tang ASC, MaPhong ASC";
        List<String> rooms = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(rs.getString("MaPhong"));
            }
        }
        return rooms;
    }

    public boolean existsSoHoKhau(String soHoKhau, Integer excludeMaHo) throws SQLException {
        if (soHoKhau == null || soHoKhau.isBlank()) {
            return false;
        }
        StringBuilder sql = new StringBuilder("SELECT 1 FROM HoGiaDinh WHERE SoHoKhau = ?");
        if (excludeMaHo != null) {
            sql.append(" AND MaHo <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, soHoKhau.trim());
            if (excludeMaHo != null) {
                ps.setInt(2, excludeMaHo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasActiveHouseholdInRoom(String maPhong, Integer excludeMaHo) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT 1 FROM HoGiaDinh
                WHERE MaPhong = ? AND TrangThaiHo = N'Đang ở'
                """);
        if (excludeMaHo != null) {
            sql.append(" AND MaHo <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, maPhong);
            if (excludeMaHo != null) {
                ps.setInt(2, excludeMaHo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(HoGiaDinh ho, boolean syncPhongStatus) throws SQLException {
        String insertSql = """
                INSERT INTO HoGiaDinh (MaPhong, SoHoKhau, NgayDangKy, TrangThaiHo, GhiChu)
                OUTPUT INSERTED.MaHo
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newMaHo = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, ho.getMaPhong());
                    ps.setString(2, blankToNull(ho.getSoHoKhau()));
                    if (ho.getNgayDangKy() != null) {
                        ps.setDate(3, Date.valueOf(ho.getNgayDangKy()));
                    } else {
                        ps.setDate(3, Date.valueOf(LocalDate.now()));
                    }
                    ps.setString(4, ho.getTrangThaiHo());
                    ps.setString(5, blankToNull(ho.getGhiChu()));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            newMaHo = rs.getInt(1);
                        }
                    }
                }

                if (syncPhongStatus && ho.getMaPhong() != null && !ho.getMaPhong().isBlank()) {
                    syncRoomOccupancy(conn, ho.getMaPhong());
                }

                conn.commit();
                return newMaHo;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void update(HoGiaDinh ho, String oldMaPhong, boolean syncPhongStatus) throws SQLException {
        String updateSql = """
                UPDATE HoGiaDinh
                SET MaPhong = ?,
                    SoHoKhau = ?,
                    NgayDangKy = ?,
                    TrangThaiHo = ?,
                    GhiChu = ?
                WHERE MaHo = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, ho.getMaPhong());
                    ps.setString(2, blankToNull(ho.getSoHoKhau()));
                    if (ho.getNgayDangKy() != null) {
                        ps.setDate(3, Date.valueOf(ho.getNgayDangKy()));
                    } else {
                        ps.setDate(3, Date.valueOf(LocalDate.now()));
                    }
                    ps.setString(4, ho.getTrangThaiHo());
                    ps.setString(5, blankToNull(ho.getGhiChu()));
                    ps.setInt(6, ho.getMaHo());
                    ps.executeUpdate();
                }

                if (syncPhongStatus) {
                    if (oldMaPhong != null && !oldMaPhong.isBlank()) {
                        syncRoomOccupancy(conn, oldMaPhong);
                    }
                    if (ho.getMaPhong() != null && !ho.getMaPhong().isBlank()) {
                        syncRoomOccupancy(conn, ho.getMaPhong());
                    }
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean hasRelatedRecords(int maHo) throws SQLException {
        String sql = """
                SELECT 1 WHERE EXISTS (SELECT 1 FROM NhanKhau WHERE MaHo = ?)
                   OR EXISTS (SELECT 1 FROM HoaDon WHERE MaHo = ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHo);
            ps.setInt(2, maHo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(int maHo, String maPhong, boolean syncPhongStatus) throws SQLException {
        String deleteSql = "DELETE FROM HoGiaDinh WHERE MaHo = ?";
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                    ps.setInt(1, maHo);
                    ps.executeUpdate();
                }

                if (syncPhongStatus && maPhong != null && !maPhong.isBlank()) {
                    syncRoomOccupancy(conn, maPhong);
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void syncRoomOccupancy(Connection conn, String maPhong) throws SQLException {
        String checkActiveSql = """
                SELECT COUNT(1) FROM HoGiaDinh
                WHERE MaPhong = ? AND TrangThaiHo = N'Đang ở'
                """;
        boolean hasActive = false;
        try (PreparedStatement ps = conn.prepareStatement(checkActiveSql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    hasActive = rs.getInt(1) > 0;
                }
            }
        }

        String updateRoomSql = """
                UPDATE Phong
                SET TrangThai = ?
                WHERE MaPhong = ? AND TrangThai <> N'Bảo trì'
                """;
        try (PreparedStatement ps = conn.prepareStatement(updateRoomSql)) {
            ps.setString(1, hasActive ? "Đang sử dụng" : "Còn trống");
            ps.setString(2, maPhong);
            ps.executeUpdate();
        }
    }

    private HoGiaDinh mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("NgayDangKy");
        LocalDate ngayDangKy = (sqlDate != null) ? sqlDate.toLocalDate() : null;

        HoGiaDinh ho = new HoGiaDinh(
                rs.getInt("MaHo"),
                rs.getString("MaPhong"),
                rs.getString("SoHoKhau"),
                ngayDangKy,
                rs.getString("TrangThaiHo"),
                rs.getString("GhiChu")
        );
        ho.setTenChuHo(rs.getString("TenChuHo"));
        ho.setSdtChuHo(rs.getString("SdtChuHo"));
        return ho;
    }

    private String blankToNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
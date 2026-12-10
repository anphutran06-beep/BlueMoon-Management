package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.Phong;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongRepository {

    public List<Phong> findAll() throws SQLException {
        String sql = """
                SELECT MaPhong, DiaChi, Tang, DienTich, GiaCoBan, TrangThai, GhiChu
                FROM Phong
                ORDER BY Tang ASC, MaPhong ASC
                """;
        List<Phong> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Phong> search(String keyword, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT MaPhong, DiaChi, Tang, DienTich, GiaCoBan, TrangThai, GhiChu
                FROM Phong
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        String kw = (keyword == null) ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append(" AND (MaPhong LIKE ? OR CAST(Tang AS NVARCHAR(20)) LIKE ?)");
            params.add("%" + kw + "%");
            params.add("%" + kw + "%");
        }

        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append(" AND TrangThai = ?");
            params.add(trangThai);
        }

        sql.append(" ORDER BY Tang ASC, MaPhong ASC");

        List<Phong> list = new ArrayList<>();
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

    public boolean existsById(String maPhong) throws SQLException {
        String sql = "SELECT 1 FROM Phong WHERE MaPhong = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Phong phong) throws SQLException {
        String sql = """
                INSERT INTO Phong (MaPhong, DiaChi, Tang, DienTich, GiaCoBan, TrangThai, GhiChu)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phong.getMaPhong());
            ps.setString(2, phong.getDiaChi());
            ps.setInt(3, phong.getTang());
            ps.setBigDecimal(4, phong.getDienTich());
            ps.setBigDecimal(5, phong.getGiaCoBan());
            ps.setString(6, phong.getTrangThai());
            ps.setString(7, phong.getGhiChu());
            ps.executeUpdate();
        }
    }

    public void update(Phong phong) throws SQLException {
        String sql = """
                UPDATE Phong
                SET DiaChi = ?,
                    Tang = ?,
                    DienTich = ?,
                    GiaCoBan = ?,
                    TrangThai = ?,
                    GhiChu = ?
                WHERE MaPhong = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phong.getDiaChi());
            ps.setInt(2, phong.getTang());
            ps.setBigDecimal(3, phong.getDienTich());
            ps.setBigDecimal(4, phong.getGiaCoBan());
            ps.setString(5, phong.getTrangThai());
            ps.setString(6, phong.getGhiChu());
            ps.setString(7, phong.getMaPhong());
            ps.executeUpdate();
        }
    }

    public boolean hasRelatedRecords(String maPhong) throws SQLException {
        String sql = """
                SELECT 1 WHERE EXISTS (SELECT 1 FROM HoGiaDinh WHERE MaPhong = ?)
                   OR EXISTS (SELECT 1 FROM ChiSoDienNuoc WHERE MaPhong = ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setString(2, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(String maPhong) throws SQLException {
        String sql = "DELETE FROM Phong WHERE MaPhong = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.executeUpdate();
        }
    }

    private Phong mapRow(ResultSet rs) throws SQLException {
        BigDecimal gia = rs.getBigDecimal("GiaCoBan");
        return new Phong(
                rs.getString("MaPhong"),
                rs.getString("DiaChi"),
                rs.getInt("Tang"),
                rs.getBigDecimal("DienTich"),
                gia != null ? gia : BigDecimal.ZERO,
                rs.getString("TrangThai"),
                rs.getString("GhiChu")
        );
    }
}

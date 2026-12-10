package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.NhanKhau;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NhanKhauRepository {

    private static final String BASE_SELECT = """
            SELECT nk.MaNhanKhau,
                   nk.MaHo,
                   nk.MaTK,
                   nk.HoTen,
                   nk.CCCD,
                   nk.NgaySinh,
                   nk.GioiTinh,
                   nk.QuanHeChuHo,
                   nk.LaChuHo,
                   nk.SoDienThoai,
                   nk.SDTDuPhong,
                   nk.DiaChiThuongTru,
                   nk.NgayTao,
                   h.MaPhong,
                   h.SoHoKhau
            FROM NhanKhau nk
            JOIN HoGiaDinh h ON h.MaHo = nk.MaHo
            """;

    public List<NhanKhau> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY h.MaPhong ASC, nk.LaChuHo DESC, nk.MaNhanKhau ASC";
        List<NhanKhau> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<NhanKhau> search(String keyword, Integer maHo, Boolean onlyChuHo) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (maHo != null && maHo > 0) {
            sql.append(" AND nk.MaHo = ? ");
            params.add(maHo);
        }

        if (Boolean.TRUE.equals(onlyChuHo)) {
            sql.append(" AND nk.LaChuHo = 1 ");
        }

        String kw = (keyword == null) ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append("""
                    AND (
                        nk.HoTen LIKE ?
                        OR nk.CCCD LIKE ?
                        OR nk.SoDienThoai LIKE ?
                        OR h.MaPhong LIKE ?
                        OR h.SoHoKhau LIKE ?
                    )
                    """);
            String likePattern = "%" + kw + "%";
            for (int i = 0; i < 5; i++) {
                params.add(likePattern);
            }
        }

        sql.append(" ORDER BY h.MaPhong ASC, nk.LaChuHo DESC, nk.MaNhanKhau ASC");

        List<NhanKhau> list = new ArrayList<>();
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

    public List<String> findHoGiaDinhOptions() throws SQLException {
        String sql = """
                SELECT h.MaHo, h.MaPhong, h.SoHoKhau, h.TrangThaiHo
                FROM HoGiaDinh h
                ORDER BY h.MaPhong ASC, h.MaHo ASC
                """;
        List<String> options = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int maHo = rs.getInt("MaHo");
                String maPhong = rs.getString("MaPhong");
                String shk = rs.getString("SoHoKhau");
                String tt = rs.getString("TrangThaiHo");
                String label = "#" + maHo + " - " + maPhong
                        + (shk != null && !shk.isBlank() ? " (" + shk + ")" : "")
                        + " [" + tt + "]";
                options.add(label);
            }
        }
        return options;
    }

    public boolean existsCccd(String cccd, Integer excludeMaNhanKhau) throws SQLException {
        String clean = blankToNull(cccd);
        if (clean == null) {
            return false;
        }
        StringBuilder sql = new StringBuilder("SELECT 1 FROM NhanKhau WHERE CCCD = ?");
        if (excludeMaNhanKhau != null) {
            sql.append(" AND MaNhanKhau <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, clean);
            if (excludeMaNhanKhau != null) {
                ps.setInt(2, excludeMaNhanKhau);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsMaTK(Integer maTK, Integer excludeMaNhanKhau) throws SQLException {
        if (maTK == null) {
            return false;
        }
        StringBuilder sql = new StringBuilder("SELECT 1 FROM NhanKhau WHERE MaTK = ?");
        if (excludeMaNhanKhau != null) {
            sql.append(" AND MaNhanKhau <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, maTK);
            if (excludeMaNhanKhau != null) {
                ps.setInt(2, excludeMaNhanKhau);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasChuHoInHo(int maHo, Integer excludeMaNhanKhau) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT 1 FROM NhanKhau WHERE MaHo = ? AND LaChuHo = 1");
        if (excludeMaNhanKhau != null) {
            sql.append(" AND MaNhanKhau <> ?");
        }
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, maHo);
            if (excludeMaNhanKhau != null) {
                ps.setInt(2, excludeMaNhanKhau);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(NhanKhau nk) throws SQLException {
        String sql = """
                INSERT INTO NhanKhau (
                    MaHo, MaTK, HoTen, CCCD, NgaySinh, GioiTinh,
                    QuanHeChuHo, LaChuHo, SoDienThoai, SDTDuPhong, DiaChiThuongTru
                )
                OUTPUT INSERTED.MaNhanKhau
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nk.getMaHo());
            if (nk.getMaTK() != null) {
                ps.setInt(2, nk.getMaTK());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, nk.getHoTen().trim());
            ps.setString(4, blankToNull(nk.getCccd()));
            if (nk.getNgaySinh() != null) {
                ps.setDate(5, Date.valueOf(nk.getNgaySinh()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, blankToNull(nk.getGioiTinh()));
            ps.setString(7, nk.isLaChuHo() ? "Chủ hộ" : blankToNull(nk.getQuanHeChuHo()));
            ps.setBoolean(8, nk.isLaChuHo());
            ps.setString(9, blankToNull(nk.getSoDienThoai()));
            ps.setString(10, blankToNull(nk.getSdtDuPhong()));
            ps.setString(11, blankToNull(nk.getDiaChiThuongTru()));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void update(NhanKhau nk) throws SQLException {
        String sql = """
                UPDATE NhanKhau
                SET MaHo = ?,
                    MaTK = ?,
                    HoTen = ?,
                    CCCD = ?,
                    NgaySinh = ?,
                    GioiTinh = ?,
                    QuanHeChuHo = ?,
                    LaChuHo = ?,
                    SoDienThoai = ?,
                    SDTDuPhong = ?,
                    DiaChiThuongTru = ?
                WHERE MaNhanKhau = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nk.getMaHo());
            if (nk.getMaTK() != null) {
                ps.setInt(2, nk.getMaTK());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, nk.getHoTen().trim());
            ps.setString(4, blankToNull(nk.getCccd()));
            if (nk.getNgaySinh() != null) {
                ps.setDate(5, Date.valueOf(nk.getNgaySinh()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, blankToNull(nk.getGioiTinh()));
            ps.setString(7, nk.isLaChuHo() ? "Chủ hộ" : blankToNull(nk.getQuanHeChuHo()));
            ps.setBoolean(8, nk.isLaChuHo());
            ps.setString(9, blankToNull(nk.getSoDienThoai()));
            ps.setString(10, blankToNull(nk.getSdtDuPhong()));
            ps.setString(11, blankToNull(nk.getDiaChiThuongTru()));
            ps.setInt(12, nk.getMaNhanKhau());
            ps.executeUpdate();
        }
    }

    public boolean hasBienDong(int maNhanKhau) throws SQLException {
        String sql = "SELECT 1 FROM BienDongNhanKhau WHERE MaNhanKhau = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNhanKhau);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(int maNhanKhau) throws SQLException {
        String sql = "DELETE FROM NhanKhau WHERE MaNhanKhau = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNhanKhau);
            ps.executeUpdate();
        }
    }

    private NhanKhau mapRow(ResultSet rs) throws SQLException {
        int rawMaTK = rs.getInt("MaTK");
        Integer maTK = rs.wasNull() ? null : rawMaTK;

        Date sqlNgaySinh = rs.getDate("NgaySinh");
        LocalDate ngaySinh = (sqlNgaySinh != null) ? sqlNgaySinh.toLocalDate() : null;

        Timestamp tsNgayTao = rs.getTimestamp("NgayTao");
        LocalDateTime ngayTao = (tsNgayTao != null) ? tsNgayTao.toLocalDateTime() : null;

        NhanKhau nk = new NhanKhau(
                rs.getInt("MaNhanKhau"),
                rs.getInt("MaHo"),
                maTK,
                rs.getString("HoTen"),
                rs.getString("CCCD"),
                ngaySinh,
                rs.getString("GioiTinh"),
                rs.getString("QuanHeChuHo"),
                rs.getBoolean("LaChuHo"),
                rs.getString("SoDienThoai"),
                rs.getString("SDTDuPhong"),
                rs.getString("DiaChiThuongTru"),
                ngayTao
        );
        nk.setMaPhong(rs.getString("MaPhong"));
        nk.setSoHoKhau(rs.getString("SoHoKhau"));
        return nk;
    }

    private String blankToNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.NhanKhauChuaCoTaiKhoanDTO;
import vn.bluemoon.model.TaiKhoan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn và cập nhật dữ liệu bảng TaiKhoan và liên kết NhanKhau (FT-11).
 */
public class TaiKhoanRepository {

    public TaiKhoan findByTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = """
            SELECT tk.MaTK, tk.TenDangNhap, tk.MatKhauHash, tk.HoTen, tk.SoDienThoai,
                   tk.VaiTro, tk.TrangThai, tk.NgayTao,
                   nk.MaNhanKhau, nk.MaHo, hgd.MaPhong
            FROM TaiKhoan tk
            LEFT JOIN NhanKhau nk ON tk.MaTK = nk.MaTK
            LEFT JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            WHERE tk.TenDangNhap = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    public TaiKhoan findById(int maTK) throws SQLException {
        String sql = """
            SELECT tk.MaTK, tk.TenDangNhap, tk.MatKhauHash, tk.HoTen, tk.SoDienThoai,
                   tk.VaiTro, tk.TrangThai, tk.NgayTao,
                   nk.MaNhanKhau, nk.MaHo, hgd.MaPhong
            FROM TaiKhoan tk
            LEFT JOIN NhanKhau nk ON tk.MaTK = nk.MaTK
            LEFT JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            WHERE tk.MaTK = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    public List<TaiKhoan> findAllWithPhong(String keyword, String vaiTro, Boolean trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder("""
            SELECT tk.MaTK, tk.TenDangNhap, tk.MatKhauHash, tk.HoTen, tk.SoDienThoai,
                   tk.VaiTro, tk.TrangThai, tk.NgayTao,
                   nk.MaNhanKhau, nk.MaHo, hgd.MaPhong
            FROM TaiKhoan tk
            LEFT JOIN NhanKhau nk ON tk.MaTK = nk.MaTK
            LEFT JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            WHERE 1 = 1
            """);

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            sql.append(" AND (tk.TenDangNhap LIKE ? OR tk.HoTen LIKE ? OR ISNULL(tk.SoDienThoai, '') LIKE ? OR ISNULL(hgd.MaPhong, '') LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (vaiTro != null && !vaiTro.isBlank() && !"ALL".equalsIgnoreCase(vaiTro)) {
            sql.append(" AND tk.VaiTro = ?");
            params.add(vaiTro.trim().toUpperCase());
        }
        if (trangThai != null) {
            sql.append(" AND tk.TrangThai = ?");
            params.add(trangThai);
        }
        sql.append(" ORDER BY tk.MaTK ASC");

        List<TaiKhoan> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTaiKhoan(rs));
                }
            }
        }
        return list;
    }

    public boolean existsByTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = "SELECT 1 FROM TaiKhoan WHERE TenDangNhap = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<NhanKhauChuaCoTaiKhoanDTO> findNhanKhauChuaCoTaiKhoan() throws SQLException {
        String sql = """
            SELECT nk.MaNhanKhau, nk.MaHo, hgd.MaPhong, nk.HoTen, nk.CCCD, nk.SoDienThoai, nk.LaChuHo
            FROM NhanKhau nk
            JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            WHERE nk.MaTK IS NULL AND hgd.TrangThaiHo = N'Đang ở'
            ORDER BY hgd.MaPhong ASC, nk.LaChuHo DESC, nk.HoTen ASC
            """;

        List<NhanKhauChuaCoTaiKhoanDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapNhanKhauChuaCoTaiKhoan(rs));
            }
        }
        return list;
    }

    public NhanKhauChuaCoTaiKhoanDTO findNhanKhauMatchForRegister(String maPhong, String cccdOrSdt) throws SQLException {
        String sql = """
            SELECT TOP 1 nk.MaNhanKhau, nk.MaHo, hgd.MaPhong, nk.HoTen, nk.CCCD, nk.SoDienThoai, nk.LaChuHo
            FROM NhanKhau nk
            JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            WHERE UPPER(hgd.MaPhong) = UPPER(?)
              AND hgd.TrangThaiHo = N'Đang ở'
              AND nk.MaTK IS NULL
              AND (nk.CCCD = ? OR nk.SoDienThoai = ?)
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong.trim());
            ps.setString(2, cccdOrSdt.trim());
            ps.setString(3, cccdOrSdt.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapNhanKhauChuaCoTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    public int insertTaiKhoanAndOptionalLinkNhanKhau(TaiKhoan tk, Integer maNhanKhau) throws SQLException {
        String insertSql = """
            INSERT INTO TaiKhoan (TenDangNhap, MatKhauHash, HoTen, SoDienThoai, VaiTro, TrangThai)
            OUTPUT INSERTED.MaTK
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        String linkSql = "UPDATE NhanKhau SET MaTK = ? WHERE MaNhanKhau = ? AND MaTK IS NULL";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newMaTK;
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, tk.getTenDangNhap());
                    ps.setString(2, tk.getMatKhauHash());
                    ps.setString(3, tk.getHoTen());
                    ps.setString(4, (tk.getSoDienThoai() == null || tk.getSoDienThoai().isBlank()) ? null : tk.getSoDienThoai().trim());
                    ps.setString(5, tk.getVaiTro());
                    ps.setBoolean(6, tk.isTrangThai());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tạo được bản ghi tài khoản mới.");
                        }
                        newMaTK = rs.getInt(1);
                    }
                }

                if (maNhanKhau != null) {
                    try (PreparedStatement psLink = conn.prepareStatement(linkSql)) {
                        psLink.setInt(1, newMaTK);
                        psLink.setInt(2, maNhanKhau);
                        int updated = psLink.executeUpdate();
                        if (updated != 1) {
                            throw new SQLException("Nhân khẩu được chọn đã có tài khoản hoặc không tồn tại.");
                        }
                    }
                }

                conn.commit();
                return newMaTK;
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException(ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateThongTinTaiKhoan(int maTK, String hoTen, String soDienThoai, String vaiTro) throws SQLException {
        String sql = "UPDATE TaiKhoan SET HoTen = ?, SoDienThoai = ?, VaiTro = ? WHERE MaTK = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hoTen.trim());
            ps.setString(2, (soDienThoai == null || soDienThoai.isBlank()) ? null : soDienThoai.trim());
            ps.setString(3, vaiTro);
            ps.setInt(4, maTK);
            ps.executeUpdate();
        }
    }

    public void updateTrangThai(int maTK, boolean trangThai) throws SQLException {
        String sql = "UPDATE TaiKhoan SET TrangThai = ? WHERE MaTK = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setInt(2, maTK);
            ps.executeUpdate();
        }
    }

    public void updateMatKhauHash(int maTK, String matKhauHash) throws SQLException {
        String sql = "UPDATE TaiKhoan SET MatKhauHash = ? WHERE MaTK = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matKhauHash);
            ps.setInt(2, maTK);
            ps.executeUpdate();
        }
    }

    public void linkNhanKhauToTaiKhoan(int maTK, int maNhanKhau) throws SQLException {
        String unlinkOldSql = "UPDATE NhanKhau SET MaTK = NULL WHERE MaTK = ?";
        String linkNewSql = "UPDATE NhanKhau SET MaTK = ? WHERE MaNhanKhau = ? AND MaTK IS NULL";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psUnlink = conn.prepareStatement(unlinkOldSql)) {
                    psUnlink.setInt(1, maTK);
                    psUnlink.executeUpdate();
                }
                try (PreparedStatement psLink = conn.prepareStatement(linkNewSql)) {
                    psLink.setInt(1, maTK);
                    psLink.setInt(2, maNhanKhau);
                    int updated = psLink.executeUpdate();
                    if (updated != 1) {
                        throw new SQLException("Nhân khẩu này đã được gắn với tài khoản khác hoặc không tồn tại.");
                    }
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException(ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private TaiKhoan mapTaiKhoan(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTK(rs.getInt("MaTK"));
        tk.setTenDangNhap(rs.getString("TenDangNhap"));
        tk.setMatKhauHash(rs.getString("MatKhauHash"));
        tk.setHoTen(rs.getString("HoTen"));
        tk.setSoDienThoai(rs.getString("SoDienThoai"));
        tk.setVaiTro(rs.getString("VaiTro"));
        tk.setTrangThai(rs.getBoolean("TrangThai"));
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        tk.setNgayTao(ngayTao != null ? ngayTao.toLocalDateTime() : null);

        int maNK = rs.getInt("MaNhanKhau");
        tk.setMaNhanKhau(rs.wasNull() ? null : maNK);
        int maHo = rs.getInt("MaHo");
        tk.setMaHo(rs.wasNull() ? null : maHo);
        tk.setMaPhong(rs.getString("MaPhong"));
        return tk;
    }

    private NhanKhauChuaCoTaiKhoanDTO mapNhanKhauChuaCoTaiKhoan(ResultSet rs) throws SQLException {
        NhanKhauChuaCoTaiKhoanDTO dto = new NhanKhauChuaCoTaiKhoanDTO();
        dto.setMaNhanKhau(rs.getInt("MaNhanKhau"));
        dto.setMaHo(rs.getInt("MaHo"));
        dto.setMaPhong(rs.getString("MaPhong"));
        dto.setHoTen(rs.getString("HoTen"));
        dto.setCccd(rs.getString("CCCD"));
        dto.setSoDienThoai(rs.getString("SoDienThoai"));
        dto.setLaChuHo(rs.getBoolean("LaChuHo"));
        return dto;
    }
}

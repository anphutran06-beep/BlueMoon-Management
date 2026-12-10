package vn.bluemoon.repository;

import vn.bluemoon.config.DatabaseConfig;
import vn.bluemoon.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn dữ liệu Cổng cư dân (FT-06, FT-07).
 * Mọi câu truy vấn đều ràng buộc theo MaTK đang đăng nhập để chặn truy cập chéo (FT-09).
 */
public class CongCuDanRepository {

    public ThongTinCuDanDTO findThongTinCanHoByMaTK(int maTK) throws SQLException {
        String sql = """
            SELECT nk.MaTK, nk.MaNhanKhau, nk.MaHo, hgd.MaPhong,
                   p.DiaChi AS DiaChiPhong, p.Tang, p.DienTich,
                   hgd.SoHoKhau, hgd.NgayDangKy, hgd.TrangThaiHo,
                   nk.HoTen, nk.QuanHeChuHo, nk.LaChuHo, nk.SoDienThoai
            FROM NhanKhau nk
            JOIN HoGiaDinh hgd ON nk.MaHo = hgd.MaHo
            JOIN Phong p ON hgd.MaPhong = p.MaPhong
            WHERE nk.MaTK = ?
            """;

        ThongTinCuDanDTO info = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    info = new ThongTinCuDanDTO();
                    info.setMaTK(rs.getInt("MaTK"));
                    info.setMaNhanKhau(rs.getInt("MaNhanKhau"));
                    info.setMaHo(rs.getInt("MaHo"));
                    info.setMaPhong(rs.getString("MaPhong"));
                    info.setDiaChiPhong(rs.getString("DiaChiPhong"));
                    info.setTang(rs.getInt("Tang"));
                    info.setDienTich(rs.getBigDecimal("DienTich"));
                    info.setSoHoKhau(rs.getString("SoHoKhau"));
                    Date ngayDK = rs.getDate("NgayDangKy");
                    info.setNgayDangKy(ngayDK != null ? ngayDK.toLocalDate() : null);
                    info.setTrangThaiHo(rs.getString("TrangThaiHo"));
                    info.setHoTen(rs.getString("HoTen"));
                    info.setQuanHeChuHo(rs.getString("QuanHeChuHo"));
                    info.setLaChuHo(rs.getBoolean("LaChuHo"));
                    info.setSoDienThoai(rs.getString("SoDienThoai"));
                }
            }
        }

        if (info != null) {
            info.setThanhVienTrongHo(findThanhVienByMaHoAndMaTK(info.getMaHo(), maTK));
        }
        return info;
    }

    private List<ThongTinCuDanDTO.ThanhVienHo> findThanhVienByMaHoAndMaTK(int maHo, int maTK) throws SQLException {
        String sql = """
            SELECT tv.HoTen, tv.QuanHeChuHo, tv.LaChuHo, tv.GioiTinh, tv.NgaySinh, tv.SoDienThoai
            FROM NhanKhau tv
            WHERE tv.MaHo = ?
              AND EXISTS (SELECT 1 FROM NhanKhau me WHERE me.MaHo = tv.MaHo AND me.MaTK = ?)
            ORDER BY tv.LaChuHo DESC, tv.HoTen ASC
            """;

        List<ThongTinCuDanDTO.ThanhVienHo> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHo);
            ps.setInt(2, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThongTinCuDanDTO.ThanhVienHo tv = new ThongTinCuDanDTO.ThanhVienHo();
                    tv.setHoTen(rs.getString("HoTen"));
                    tv.setQuanHeChuHo(rs.getString("QuanHeChuHo"));
                    tv.setLaChuHo(rs.getBoolean("LaChuHo"));
                    tv.setGioiTinh(rs.getString("GioiTinh"));
                    Date ns = rs.getDate("NgaySinh");
                    tv.setNgaySinh(ns != null ? ns.toLocalDate() : null);
                    tv.setSoDienThoai(rs.getString("SoDienThoai"));
                    list.add(tv);
                }
            }
        }
        return list;
    }

    public List<HoaDonCuDanDTO> findHoaDonByMaTK(int maTK, Integer nam, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder("""
            SELECT hd.MaHD, hd.MaHo, hgd.MaPhong,
                   ISNULL(chuHo.HoTen, N'Chưa cập nhật') AS TenChuHo,
                   hd.Thang, hd.Nam, hd.TongTien,
                   ISNULL(tt.DaThu, 0) AS DaThanhToan,
                   (hd.TongTien - ISNULL(tt.DaThu, 0)) AS ConNo,
                   hd.TrangThai, hd.HanChot, hd.NgayTao
            FROM HoaDon hd
            JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo AND nk.MaTK = ?
            LEFT JOIN NhanKhau chuHo ON hgd.MaHo = chuHo.MaHo AND chuHo.LaChuHo = 1
            LEFT JOIN (
                SELECT MaHD, SUM(SoTien) AS DaThu
                FROM ThanhToan
                WHERE TrangThai = N'Thành công'
                GROUP BY MaHD
            ) tt ON hd.MaHD = tt.MaHD
            WHERE 1 = 1
            """);

        List<Object> params = new ArrayList<>();
        params.add(maTK);
        if (nam != null && nam > 0) {
            sql.append(" AND hd.Nam = ?");
            params.add(nam);
        }
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equalsIgnoreCase(trangThai)) {
            sql.append(" AND hd.TrangThai = ?");
            params.add(trangThai);
        }
        sql.append(" ORDER BY hd.Nam DESC, hd.Thang DESC, hd.MaHD DESC");

        List<HoaDonCuDanDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHoaDon(rs));
                }
            }
        }
        return list;
    }

    public boolean isHoaDonOwnedByMaTK(int maTK, int maHD) throws SQLException {
        String sql = """
            SELECT 1
            FROM HoaDon hd
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo
            WHERE hd.MaHD = ? AND nk.MaTK = ?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public HoaDonCuDanDTO findHoaDonByMaHDAndMaTK(int maHD, int maTK) throws SQLException {
        String sql = """
            SELECT hd.MaHD, hd.MaHo, hgd.MaPhong,
                   ISNULL(chuHo.HoTen, N'Chưa cập nhật') AS TenChuHo,
                   hd.Thang, hd.Nam, hd.TongTien,
                   ISNULL(tt.DaThu, 0) AS DaThanhToan,
                   (hd.TongTien - ISNULL(tt.DaThu, 0)) AS ConNo,
                   hd.TrangThai, hd.HanChot, hd.NgayTao
            FROM HoaDon hd
            JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo AND nk.MaTK = ?
            LEFT JOIN NhanKhau chuHo ON hgd.MaHo = chuHo.MaHo AND chuHo.LaChuHo = 1
            LEFT JOIN (
                SELECT MaHD, SUM(SoTien) AS DaThu
                FROM ThanhToan
                WHERE TrangThai = N'Thành công'
                GROUP BY MaHD
            ) tt ON hd.MaHD = tt.MaHD
            WHERE hd.MaHD = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            ps.setInt(2, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapHoaDon(rs);
                }
            }
        }
        return null;
    }

    public List<ChiTietHoaDonCuDanDTO> findChiTietByMaHDAndMaTK(int maHD, int maTK) throws SQLException {
        String sql = """
            SELECT ct.MaCTHD, ct.MaHD, ct.MaKhoanThu, dm.TenKhoanThu, dm.DonViTinh,
                   dm.LoaiPhi, ct.SoLuong, ct.DonGiaApDung, ct.ThanhTien
            FROM ChiTietHoaDon ct
            JOIN DanhMucKhoanThu dm ON ct.MaKhoanThu = dm.MaKhoanThu
            JOIN HoaDon hd ON ct.MaHD = hd.MaHD
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo
            WHERE ct.MaHD = ? AND nk.MaTK = ?
            ORDER BY ct.MaCTHD ASC
            """;

        List<ChiTietHoaDonCuDanDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDonCuDanDTO item = new ChiTietHoaDonCuDanDTO();
                    item.setMaCTHD(rs.getInt("MaCTHD"));
                    item.setMaHD(rs.getInt("MaHD"));
                    item.setMaKhoanThu(rs.getInt("MaKhoanThu"));
                    item.setTenKhoanThu(rs.getString("TenKhoanThu"));
                    item.setDonViTinh(rs.getString("DonViTinh"));
                    item.setLoaiPhi(rs.getString("LoaiPhi"));
                    item.setSoLuong(rs.getBigDecimal("SoLuong"));
                    item.setDonGiaApDung(rs.getBigDecimal("DonGiaApDung"));
                    item.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public ChiSoDienNuocDTO findChiSoDienNuocByMaHDAndMaTK(int maHD, int maTK) throws SQLException {
        String sql = """
            SELECT cs.MaPhong, cs.Thang, cs.Nam, cs.DienCu, cs.DienMoi, cs.NuocCu, cs.NuocMoi, cs.NgayChot
            FROM ChiSoDienNuoc cs
            JOIN HoGiaDinh hgd ON cs.MaPhong = hgd.MaPhong
            JOIN HoaDon hd ON hd.MaHo = hgd.MaHo AND hd.Thang = cs.Thang AND hd.Nam = cs.Nam
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo
            WHERE hd.MaHD = ? AND nk.MaTK = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChiSoDienNuocDTO cs = new ChiSoDienNuocDTO();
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
            }
        }
        return null;
    }

    public List<ThanhToanCuDanDTO> findThanhToanByMaHDAndMaTK(int maHD, int maTK) throws SQLException {
        String sql = """
            SELECT tt.MaThanhToan, tt.MaHD, hd.Thang, hd.Nam, hgd.MaPhong,
                   tt.SoTien, tt.HinhThuc, tt.NgayThanhToan, tt.MaGiaoDich, tt.TrangThai
            FROM ThanhToan tt
            JOIN HoaDon hd ON tt.MaHD = hd.MaHD
            JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo
            WHERE tt.MaHD = ? AND nk.MaTK = ?
            ORDER BY tt.NgayThanhToan DESC
            """;
        return queryThanhToanList(sql, maHD, maTK);
    }

    public List<ThanhToanCuDanDTO> findAllThanhToanByMaTK(int maTK) throws SQLException {
        String sql = """
            SELECT tt.MaThanhToan, tt.MaHD, hd.Thang, hd.Nam, hgd.MaPhong,
                   tt.SoTien, tt.HinhThuc, tt.NgayThanhToan, tt.MaGiaoDich, tt.TrangThai
            FROM ThanhToan tt
            JOIN HoaDon hd ON tt.MaHD = hd.MaHD
            JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
            JOIN NhanKhau nk ON nk.MaHo = hd.MaHo
            WHERE nk.MaTK = ?
            ORDER BY tt.NgayThanhToan DESC, tt.MaThanhToan DESC
            """;
        return queryThanhToanList(sql, null, maTK);
    }

    private List<ThanhToanCuDanDTO> queryThanhToanList(String sql, Integer maHD, int maTK) throws SQLException {
        List<ThanhToanCuDanDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (maHD != null) {
                ps.setInt(1, maHD);
                ps.setInt(2, maTK);
            } else {
                ps.setInt(1, maTK);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThanhToanCuDanDTO tt = new ThanhToanCuDanDTO();
                    tt.setMaThanhToan(rs.getInt("MaThanhToan"));
                    tt.setMaHD(rs.getInt("MaHD"));
                    tt.setThang(rs.getInt("Thang"));
                    tt.setNam(rs.getInt("Nam"));
                    tt.setMaPhong(rs.getString("MaPhong"));
                    tt.setSoTien(rs.getBigDecimal("SoTien"));
                    tt.setHinhThuc(rs.getString("HinhThuc"));
                    Timestamp ts = rs.getTimestamp("NgayThanhToan");
                    tt.setNgayThanhToan(ts != null ? ts.toLocalDateTime() : null);
                    tt.setMaGiaoDich(rs.getString("MaGiaoDich"));
                    tt.setTrangThai(rs.getString("TrangThai"));
                    list.add(tt);
                }
            }
        }
        return list;
    }

    private HoaDonCuDanDTO mapHoaDon(ResultSet rs) throws SQLException {
        HoaDonCuDanDTO dto = new HoaDonCuDanDTO();
        dto.setMaHD(rs.getInt("MaHD"));
        dto.setMaHo(rs.getInt("MaHo"));
        dto.setMaPhong(rs.getString("MaPhong"));
        dto.setTenChuHo(rs.getString("TenChuHo"));
        dto.setThang(rs.getInt("Thang"));
        dto.setNam(rs.getInt("Nam"));
        dto.setTongTien(rs.getBigDecimal("TongTien"));
        dto.setDaThanhToan(rs.getBigDecimal("DaThanhToan"));
        dto.setConNo(rs.getBigDecimal("ConNo"));
        dto.setTrangThai(rs.getString("TrangThai"));
        Date hanChot = rs.getDate("HanChot");
        dto.setHanChot(hanChot != null ? hanChot.toLocalDate() : null);
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        dto.setNgayTao(ngayTao != null ? ngayTao.toLocalDateTime() : null);
        return dto;
    }
}

package vn.bluemoon.service;

import vn.bluemoon.model.*;
import vn.bluemoon.repository.CongCuDanRepository;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Nghiệp vụ Cổng cư dân & xem hóa đơn trên mobile (FT-06, FT-07) kèm kiểm tra chặn truy cập chéo (FT-09).
 */
public class CongCuDanService {

    private final CongCuDanRepository repository;
    private final NumberFormat vndFormat = NumberFormat.getInstance(Locale.of("vi", "VN"));

    public CongCuDanService() {
        this(new CongCuDanRepository());
    }

    public CongCuDanService(CongCuDanRepository repository) {
        this.repository = repository;
    }

    public ThongTinCuDanDTO layThongTinCanHoCuaToi() throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireLoggedIn(session);
        return repository.findThongTinCanHoByMaTK(session.getMaTK());
    }

    public List<HoaDonCuDanDTO> layDanhSachHoaDonCuaToi(Integer nam, String trangThai) throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireLoggedIn(session);
        return repository.findHoaDonByMaTK(session.getMaTK(), nam, trangThai);
    }

    /**
     * Lấy chi tiết đầy đủ của một hóa đơn; chặn tuyệt đối truy cập chéo hóa đơn của phòng khác.
     */
    public ChiTietHoaDonDayDuDTO layChiTietHoaDonCuaToi(int maHD) throws SQLException {
        return layChiTietHoaDonTheoPhien(UserSession.getInstance(), maHD);
    }

    public ChiTietHoaDonDayDuDTO layChiTietHoaDonTheoPhien(UserSession session, int maHD) throws SQLException {
        RoleGuard.requireLoggedIn(session);
        int maTK = session.getMaTK();

        if (!repository.isHoaDonOwnedByMaTK(maTK, maHD)) {
            throw new SecurityException("Truy cập bị từ chối: Bạn chỉ được xem chi tiết hóa đơn thuộc phòng của mình.");
        }

        HoaDonCuDanDTO hoaDon = repository.findHoaDonByMaHDAndMaTK(maHD, maTK);
        if (hoaDon == null) {
            throw new SecurityException("Không tìm thấy hóa đơn hợp lệ trong phạm vi phòng của bạn.");
        }
        RoleGuard.requireOwnHousehold(session, hoaDon.getMaHo());

        ChiTietHoaDonDayDuDTO result = new ChiTietHoaDonDayDuDTO();
        result.setHoaDon(hoaDon);
        result.setDanhSachKhoanThu(repository.findChiTietByMaHDAndMaTK(maHD, maTK));
        result.setChiSoDienNuoc(repository.findChiSoDienNuocByMaHDAndMaTK(maHD, maTK));
        result.setLichSuThanhToan(repository.findThanhToanByMaHDAndMaTK(maHD, maTK));
        return result;
    }

    public List<ThanhToanCuDanDTO> layLichSuThanhToanCuaToi() throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireLoggedIn(session);
        return repository.findAllThanhToanByMaTK(session.getMaTK());
    }

    public BigDecimal tinhTongCongNo(List<HoaDonCuDanDTO> danhSachHoaDon) {
        if (danhSachHoaDon == null || danhSachHoaDon.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return danhSachHoaDon.stream()
                .filter(hd -> !"Đã hủy".equalsIgnoreCase(hd.getTrangThai()))
                .map(HoaDonCuDanDTO::getConNo)
                .filter(no -> no != null && no.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String formatVnd(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return vndFormat.format(amount);
    }
}

package vn.bluemoon.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu đầy đủ của một hóa đơn trên màn hình chi tiết mobile.
 */
public class ChiTietHoaDonDayDuDTO {
    private HoaDonCuDanDTO hoaDon;
    private ChiSoDienNuocDTO chiSoDienNuoc;
    private List<ChiTietHoaDonCuDanDTO> danhSachKhoanThu = new ArrayList<>();
    private List<ThanhToanCuDanDTO> lichSuThanhToan = new ArrayList<>();

    public HoaDonCuDanDTO getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDonCuDanDTO hoaDon) { this.hoaDon = hoaDon; }

    public ChiSoDienNuocDTO getChiSoDienNuoc() { return chiSoDienNuoc; }
    public void setChiSoDienNuoc(ChiSoDienNuocDTO chiSoDienNuoc) { this.chiSoDienNuoc = chiSoDienNuoc; }

    public List<ChiTietHoaDonCuDanDTO> getDanhSachKhoanThu() { return danhSachKhoanThu; }
    public void setDanhSachKhoanThu(List<ChiTietHoaDonCuDanDTO> danhSachKhoanThu) { this.danhSachKhoanThu = danhSachKhoanThu; }

    public List<ThanhToanCuDanDTO> getLichSuThanhToan() { return lichSuThanhToan; }
    public void setLichSuThanhToan(List<ThanhToanCuDanDTO> lichSuThanhToan) { this.lichSuThanhToan = lichSuThanhToan; }
}

package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Chỉ số điện nước của căn hộ theo kỳ hóa đơn.
 */
public class ChiSoDienNuocDTO {
    private int maChiSo;
    private String maPhong;
    private int thang;
    private int nam;
    private int dienCu;
    private int dienMoi;
    private int nuocCu;
    private int nuocMoi;
    private LocalDate ngayChot;

    // Thông tin bổ sung phục vụ màn hình chốt chỉ số & sinh hóa đơn (FT-04)
    private Integer maHo;
    private String tenChuHo;
    private BigDecimal dienTich;
    private String trangThaiPhong;
    private Integer maHD;
    private String trangThaiHoaDon;

    public ChiSoDienNuocDTO() {
    }

    public int getMaChiSo() { return maChiSo; }
    public void setMaChiSo(int maChiSo) { this.maChiSo = maChiSo; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public int getDienCu() { return dienCu; }
    public void setDienCu(int dienCu) { this.dienCu = dienCu; }

    public int getDienMoi() { return dienMoi; }
    public void setDienMoi(int dienMoi) { this.dienMoi = dienMoi; }

    public int getNuocCu() { return nuocCu; }
    public void setNuocCu(int nuocCu) { this.nuocCu = nuocCu; }

    public int getNuocMoi() { return nuocMoi; }
    public void setNuocMoi(int nuocMoi) { this.nuocMoi = nuocMoi; }

    public LocalDate getNgayChot() { return ngayChot; }
    public void setNgayChot(LocalDate ngayChot) { this.ngayChot = ngayChot; }

    public Integer getMaHo() { return maHo; }
    public void setMaHo(Integer maHo) { this.maHo = maHo; }

    public String getTenChuHo() { return tenChuHo; }
    public void setTenChuHo(String tenChuHo) { this.tenChuHo = tenChuHo; }

    public BigDecimal getDienTich() { return dienTich; }
    public void setDienTich(BigDecimal dienTich) { this.dienTich = dienTich; }

    public String getTrangThaiPhong() { return trangThaiPhong; }
    public void setTrangThaiPhong(String trangThaiPhong) { this.trangThaiPhong = trangThaiPhong; }

    public Integer getMaHD() { return maHD; }
    public void setMaHD(Integer maHD) { this.maHD = maHD; }

    public String getTrangThaiHoaDon() { return trangThaiHoaDon; }
    public void setTrangThaiHoaDon(String trangThaiHoaDon) { this.trangThaiHoaDon = trangThaiHoaDon; }

    public int getSoDienTieuThu() { return Math.max(0, dienMoi - dienCu); }
    public int getSoNuocTieuThu() { return Math.max(0, nuocMoi - nuocCu); }
}

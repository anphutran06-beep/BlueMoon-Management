package vn.bluemoon.model;

import java.time.LocalDate;

/**
 * Chỉ số điện nước của căn hộ theo kỳ hóa đơn.
 */
public class ChiSoDienNuocDTO {
    private String maPhong;
    private int thang;
    private int nam;
    private int dienCu;
    private int dienMoi;
    private int nuocCu;
    private int nuocMoi;
    private LocalDate ngayChot;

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

    public int getSoDienTieuThu() { return Math.max(0, dienMoi - dienCu); }
    public int getSoNuocTieuThu() { return Math.max(0, nuocMoi - nuocCu); }
}

package vn.bluemoon.model;

import java.math.BigDecimal;

/**
 * Chi tiết từng khoản thu trong hóa đơn của cư dân.
 */
public class ChiTietHoaDonCuDanDTO {
    private int maCTHD;
    private int maHD;
    private int maKhoanThu;
    private String tenKhoanThu;
    private String donViTinh;
    private String loaiPhi;
    private BigDecimal soLuong;
    private BigDecimal donGiaApDung;
    private BigDecimal thanhTien;

    public int getMaCTHD() { return maCTHD; }
    public void setMaCTHD(int maCTHD) { this.maCTHD = maCTHD; }

    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }

    public int getMaKhoanThu() { return maKhoanThu; }
    public void setMaKhoanThu(int maKhoanThu) { this.maKhoanThu = maKhoanThu; }

    public String getTenKhoanThu() { return tenKhoanThu; }
    public void setTenKhoanThu(String tenKhoanThu) { this.tenKhoanThu = tenKhoanThu; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public String getLoaiPhi() { return loaiPhi; }
    public void setLoaiPhi(String loaiPhi) { this.loaiPhi = loaiPhi; }

    public BigDecimal getSoLuong() { return soLuong; }
    public void setSoLuong(BigDecimal soLuong) { this.soLuong = soLuong; }

    public BigDecimal getDonGiaApDung() { return donGiaApDung; }
    public void setDonGiaApDung(BigDecimal donGiaApDung) { this.donGiaApDung = donGiaApDung; }

    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}

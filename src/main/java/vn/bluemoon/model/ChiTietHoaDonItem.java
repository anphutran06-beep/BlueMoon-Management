package vn.bluemoon.model;

import java.math.BigDecimal;

public class ChiTietHoaDonItem {
    private int maCTHD;
    private int maHD;
    private int maKhoanThu;
    private String tenKhoanThu;
    private String donViTinh;
    private BigDecimal soLuong;
    private BigDecimal donGiaApDung;
    private BigDecimal thanhTien;

    public ChiTietHoaDonItem() {
    }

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

    public BigDecimal getSoLuong() { return soLuong; }
    public void setSoLuong(BigDecimal soLuong) { this.soLuong = soLuong; }

    public BigDecimal getDonGiaApDung() { return donGiaApDung; }
    public void setDonGiaApDung(BigDecimal donGiaApDung) { this.donGiaApDung = donGiaApDung; }

    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}

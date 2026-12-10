package vn.bluemoon.model;

import java.math.BigDecimal;

public class Phong {
    private String maPhong;
    private String diaChi;
    private int tang;
    private BigDecimal dienTich;
    private BigDecimal giaCoBan;
    private String trangThai;
    private String ghiChu;

    public Phong() {
    }

    public Phong(String maPhong, String diaChi, int tang, BigDecimal dienTich,
                 BigDecimal giaCoBan, String trangThai, String ghiChu) {
        this.maPhong = maPhong;
        this.diaChi = diaChi;
        this.tang = tang;
        this.dienTich = dienTich;
        this.giaCoBan = giaCoBan;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public int getTang() {
        return tang;
    }

    public void setTang(int tang) {
        this.tang = tang;
    }

    public BigDecimal getDienTich() {
        return dienTich;
    }

    public void setDienTich(BigDecimal dienTich) {
        this.dienTich = dienTich;
    }

    public BigDecimal getGiaCoBan() {
        return giaCoBan;
    }

    public void setGiaCoBan(BigDecimal giaCoBan) {
        this.giaCoBan = giaCoBan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}

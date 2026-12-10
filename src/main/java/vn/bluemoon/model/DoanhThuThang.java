package vn.bluemoon.model;

import java.math.BigDecimal;

public class DoanhThuThang {
    private int thang;
    private int nam;
    private BigDecimal tienMat;
    private BigDecimal chuyenKhoan;
    private BigDecimal tongDoanhThu;
    private int soGiaoDich;

    public DoanhThuThang(int thang, int nam, BigDecimal tienMat, BigDecimal chuyenKhoan, int soGiaoDich) {
        this.thang = thang;
        this.nam = nam;
        this.tienMat = tienMat != null ? tienMat : BigDecimal.ZERO;
        this.chuyenKhoan = chuyenKhoan != null ? chuyenKhoan : BigDecimal.ZERO;
        this.tongDoanhThu = this.tienMat.add(this.chuyenKhoan);
        this.soGiaoDich = soGiaoDich;
    }

    public int getThang() { return thang; }
    public int getNam() { return nam; }
    public BigDecimal getTienMat() { return tienMat; }
    public BigDecimal getChuyenKhoan() { return chuyenKhoan; }
    public BigDecimal getTongDoanhThu() { return tongDoanhThu; }
    public int getSoGiaoDich() { return soGiaoDich; }

    public String getThangLabel() {
        return String.format("T%02d/%d", thang, nam);
    }
}

package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO hóa đơn hiển thị trên Cổng cư dân (FT-06 / FT-07).
 */
public class HoaDonCuDanDTO {
    private int maHD;
    private int maHo;
    private String maPhong;
    private String tenChuHo;
    private int thang;
    private int nam;
    private BigDecimal tongTien;
    private BigDecimal daThanhToan;
    private BigDecimal conNo;
    private String trangThai;
    private LocalDate hanChot;
    private LocalDateTime ngayTao;

    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }

    public int getMaHo() { return maHo; }
    public void setMaHo(int maHo) { this.maHo = maHo; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTenChuHo() { return tenChuHo; }
    public void setTenChuHo(String tenChuHo) { this.tenChuHo = tenChuHo; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public BigDecimal getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(BigDecimal daThanhToan) { this.daThanhToan = daThanhToan; }

    public BigDecimal getConNo() { return conNo; }
    public void setConNo(BigDecimal conNo) { this.conNo = conNo; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public LocalDate getHanChot() { return hanChot; }
    public void setHanChot(LocalDate hanChot) { this.hanChot = hanChot; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}

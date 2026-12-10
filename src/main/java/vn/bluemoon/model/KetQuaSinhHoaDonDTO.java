package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO chứa kết quả sau khi sinh/cập nhật hóa đơn cho một hộ gia đình (FT-04).
 */
public class KetQuaSinhHoaDonDTO {
    private int maHD;
    private int maHo;
    private String maPhong;
    private String tenChuHo;
    private int thang;
    private int nam;
    private BigDecimal tongTien;
    private String trangThaiHoaDon;
    private LocalDate hanChot;
    private boolean thanhCong;
    private boolean capNhatLai;
    private String thongBao;
    private List<ChiTietHoaDonItem> chiTietList = new ArrayList<>();

    public KetQuaSinhHoaDonDTO() {
    }

    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public int getMaHo() {
        return maHo;
    }

    public void setMaHo(int maHo) {
        this.maHo = maHo;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenChuHo() {
        return tenChuHo;
    }

    public void setTenChuHo(String tenChuHo) {
        this.tenChuHo = tenChuHo;
    }

    public int getThang() {
        return thang;
    }

    public void setThang(int thang) {
        this.thang = thang;
    }

    public int getNam() {
        return nam;
    }

    public void setNam(int nam) {
        this.nam = nam;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public String getTrangThaiHoaDon() {
        return trangThaiHoaDon;
    }

    public void setTrangThaiHoaDon(String trangThaiHoaDon) {
        this.trangThaiHoaDon = trangThaiHoaDon;
    }

    public LocalDate getHanChot() {
        return hanChot;
    }

    public void setHanChot(LocalDate hanChot) {
        this.hanChot = hanChot;
    }

    public boolean isThanhCong() {
        return thanhCong;
    }

    public void setThanhCong(boolean thanhCong) {
        this.thanhCong = thanhCong;
    }

    public boolean isCapNhatLai() {
        return capNhatLai;
    }

    public void setCapNhatLai(boolean capNhatLai) {
        this.capNhatLai = capNhatLai;
    }

    public String getThongBao() {
        return thongBao;
    }

    public void setThongBao(String thongBao) {
        this.thongBao = thongBao;
    }

    public List<ChiTietHoaDonItem> getChiTietList() {
        return chiTietList;
    }

    public void setChiTietList(List<ChiTietHoaDonItem> chiTietList) {
        this.chiTietList = (chiTietList != null) ? chiTietList : new ArrayList<>();
    }

    public String getKyHoaDon() {
        return String.format("%02d/%d", thang, nam);
    }
}

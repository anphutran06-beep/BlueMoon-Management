package vn.bluemoon.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class NhanKhau {
    private int maNhanKhau;
    private int maHo;
    private Integer maTK;
    private String hoTen;
    private String cccd;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String quanHeChuHo;
    private boolean laChuHo;
    private String soDienThoai;
    private String sdtDuPhong;
    private String diaChiThuongTru;
    private LocalDateTime ngayTao;

    // Thông tin bổ sung phục vụ hiển thị (từ HoGiaDinh / Phong)
    private String soHoKhau;
    private String maPhong;

    public NhanKhau() {
    }

    public NhanKhau(int maNhanKhau, int maHo, Integer maTK, String hoTen, String cccd,
                    LocalDate ngaySinh, String gioiTinh, String quanHeChuHo, boolean laChuHo,
                    String soDienThoai, String sdtDuPhong, String diaChiThuongTru, LocalDateTime ngayTao) {
        this.maNhanKhau = maNhanKhau;
        this.maHo = maHo;
        this.maTK = maTK;
        this.hoTen = hoTen;
        this.cccd = cccd;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.quanHeChuHo = quanHeChuHo;
        this.laChuHo = laChuHo;
        this.soDienThoai = soDienThoai;
        this.sdtDuPhong = sdtDuPhong;
        this.diaChiThuongTru = diaChiThuongTru;
        this.ngayTao = ngayTao;
    }

    public int getMaNhanKhau() {
        return maNhanKhau;
    }

    public void setMaNhanKhau(int maNhanKhau) {
        this.maNhanKhau = maNhanKhau;
    }

    public int getMaHo() {
        return maHo;
    }

    public void setMaHo(int maHo) {
        this.maHo = maHo;
    }

    public Integer getMaTK() {
        return maTK;
    }

    public void setMaTK(Integer maTK) {
        this.maTK = maTK;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getQuanHeChuHo() {
        return quanHeChuHo;
    }

    public void setQuanHeChuHo(String quanHeChuHo) {
        this.quanHeChuHo = quanHeChuHo;
    }

    public boolean isLaChuHo() {
        return laChuHo;
    }

    public void setLaChuHo(boolean laChuHo) {
        this.laChuHo = laChuHo;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getSdtDuPhong() {
        return sdtDuPhong;
    }

    public void setSdtDuPhong(String sdtDuPhong) {
        this.sdtDuPhong = sdtDuPhong;
    }

    public String getDiaChiThuongTru() {
        return diaChiThuongTru;
    }

    public void setDiaChiThuongTru(String diaChiThuongTru) {
        this.diaChiThuongTru = diaChiThuongTru;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getSoHoKhau() {
        return soHoKhau;
    }

    public void setSoHoKhau(String soHoKhau) {
        this.soHoKhau = soHoKhau;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }
}
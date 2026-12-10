package vn.bluemoon.model;

import java.time.LocalDate;

public class HoGiaDinh {
    private int maHo;
    private String maPhong;
    private String soHoKhau;
    private LocalDate ngayDangKy;
    private String trangThaiHo;
    private String ghiChu;

    // Thông tin bổ sung phục vụ hiển thị (lấy từ NhanKhau có LaChuHo = 1)
    private String tenChuHo;
    private String sdtChuHo;

    public HoGiaDinh() {
    }

    public HoGiaDinh(int maHo, String maPhong, String soHoKhau, LocalDate ngayDangKy,
                     String trangThaiHo, String ghiChu) {
        this.maHo = maHo;
        this.maPhong = maPhong;
        this.soHoKhau = soHoKhau;
        this.ngayDangKy = ngayDangKy;
        this.trangThaiHo = trangThaiHo;
        this.ghiChu = ghiChu;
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

    public String getSoHoKhau() {
        return soHoKhau;
    }

    public void setSoHoKhau(String soHoKhau) {
        this.soHoKhau = soHoKhau;
    }

    public LocalDate getNgayDangKy() {
        return ngayDangKy;
    }

    public void setNgayDangKy(LocalDate ngayDangKy) {
        this.ngayDangKy = ngayDangKy;
    }

    public String getTrangThaiHo() {
        return trangThaiHo;
    }

    public void setTrangThaiHo(String trangThaiHo) {
        this.trangThaiHo = trangThaiHo;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getTenChuHo() {
        return tenChuHo;
    }

    public void setTenChuHo(String tenChuHo) {
        this.tenChuHo = tenChuHo;
    }

    public String getSdtChuHo() {
        return sdtChuHo;
    }

    public void setSdtChuHo(String sdtChuHo) {
        this.sdtChuHo = sdtChuHo;
    }
}
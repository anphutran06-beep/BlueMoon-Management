package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO kết hợp DanhMucKhoanThu và đơn giá hiệu lực hiện tại để hiển thị bảng giá (FT-02).
 */
public class KhoanThuHienHanhDTO {
    private int maKhoanThu;
    private String tenKhoanThu;
    private String donViTinh;
    private String loaiPhi;
    private boolean batBuoc;
    private boolean trangThai;
    private BigDecimal donGiaHienTai;
    private LocalDate ngayApDungHienTai;

    public KhoanThuHienHanhDTO() {
    }

    public KhoanThuHienHanhDTO(DanhMucKhoanThu khoanThu, BigDecimal donGiaHienTai, LocalDate ngayApDungHienTai) {
        if (khoanThu != null) {
            this.maKhoanThu = khoanThu.getMaKhoanThu();
            this.tenKhoanThu = khoanThu.getTenKhoanThu();
            this.donViTinh = khoanThu.getDonViTinh();
            this.loaiPhi = khoanThu.getLoaiPhi();
            this.batBuoc = khoanThu.isBatBuoc();
            this.trangThai = khoanThu.isTrangThai();
        }
        this.donGiaHienTai = donGiaHienTai;
        this.ngayApDungHienTai = ngayApDungHienTai;
    }

    public DanhMucKhoanThu toDanhMucKhoanThu() {
        return new DanhMucKhoanThu(maKhoanThu, tenKhoanThu, donViTinh, loaiPhi, batBuoc, trangThai);
    }

    public int getMaKhoanThu() {
        return maKhoanThu;
    }

    public void setMaKhoanThu(int maKhoanThu) {
        this.maKhoanThu = maKhoanThu;
    }

    public String getTenKhoanThu() {
        return tenKhoanThu;
    }

    public void setTenKhoanThu(String tenKhoanThu) {
        this.tenKhoanThu = tenKhoanThu;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public String getLoaiPhi() {
        return loaiPhi;
    }

    public void setLoaiPhi(String loaiPhi) {
        this.loaiPhi = loaiPhi;
    }

    public boolean isBatBuoc() {
        return batBuoc;
    }

    public void setBatBuoc(boolean batBuoc) {
        this.batBuoc = batBuoc;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public BigDecimal getDonGiaHienTai() {
        return donGiaHienTai;
    }

    public void setDonGiaHienTai(BigDecimal donGiaHienTai) {
        this.donGiaHienTai = donGiaHienTai;
    }

    public LocalDate getNgayApDungHienTai() {
        return ngayApDungHienTai;
    }

    public void setNgayApDungHienTai(LocalDate ngayApDungHienTai) {
        this.ngayApDungHienTai = ngayApDungHienTai;
    }
}

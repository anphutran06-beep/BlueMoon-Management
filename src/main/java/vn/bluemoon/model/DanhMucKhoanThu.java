package vn.bluemoon.model;

/**
 * Entity ánh xạ bảng DanhMucKhoanThu trong CSDL (FT-02).
 */
public class DanhMucKhoanThu {
    private int maKhoanThu;
    private String tenKhoanThu;
    private String donViTinh;
    private String loaiPhi; // CHI_SO, DIEN_TICH, CO_DINH, TU_NGUYEN
    private boolean batBuoc;
    private boolean trangThai;

    public DanhMucKhoanThu() {
    }

    public DanhMucKhoanThu(int maKhoanThu, String tenKhoanThu, String donViTinh,
                           String loaiPhi, boolean batBuoc, boolean trangThai) {
        this.maKhoanThu = maKhoanThu;
        this.tenKhoanThu = tenKhoanThu;
        this.donViTinh = donViTinh;
        this.loaiPhi = loaiPhi;
        this.batBuoc = batBuoc;
        this.trangThai = trangThai;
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
}

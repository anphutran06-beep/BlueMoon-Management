package vn.bluemoon.model;

import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng TaiKhoan trong SQL Server kèm thông tin liên kết phòng (nếu là cư dân).
 */
public class TaiKhoan {
    private int maTK;
    private String tenDangNhap;
    private String matKhauHash;
    private String hoTen;
    private String soDienThoai;
    private String vaiTro; // ADMIN, NHAN_VIEN, CU_DAN
    private boolean trangThai;
    private LocalDateTime ngayTao;

    // Thông tin liên kết (nếu tài khoản gắn với nhân khẩu/phòng)
    private Integer maNhanKhau;
    private Integer maHo;
    private String maPhong;

    public int getMaTK() { return maTK; }
    public void setMaTK(int maTK) { this.maTK = maTK; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public Integer getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(Integer maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public Integer getMaHo() { return maHo; }
    public void setMaHo(Integer maHo) { this.maHo = maHo; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
}

package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Thông tin căn hộ và hộ gia đình của cư dân đang đăng nhập (Cổng cư dân FT-06/FT-07).
 */
public class ThongTinCuDanDTO {
    private int maTK;
    private int maNhanKhau;
    private int maHo;
    private String maPhong;
    private String diaChiPhong;
    private int tang;
    private BigDecimal dienTich;
    private String soHoKhau;
    private LocalDate ngayDangKy;
    private String trangThaiHo;
    private String hoTen;
    private String quanHeChuHo;
    private boolean laChuHo;
    private String soDienThoai;
    private List<ThanhVienHo> thanhVienTrongHo = new ArrayList<>();

    public static class ThanhVienHo {
        private String hoTen;
        private String quanHeChuHo;
        private boolean laChuHo;
        private String gioiTinh;
        private LocalDate ngaySinh;
        private String soDienThoai;

        public String getHoTen() { return hoTen; }
        public void setHoTen(String hoTen) { this.hoTen = hoTen; }

        public String getQuanHeChuHo() { return quanHeChuHo; }
        public void setQuanHeChuHo(String quanHeChuHo) { this.quanHeChuHo = quanHeChuHo; }

        public boolean isLaChuHo() { return laChuHo; }
        public void setLaChuHo(boolean laChuHo) { this.laChuHo = laChuHo; }

        public String getGioiTinh() { return gioiTinh; }
        public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

        public LocalDate getNgaySinh() { return ngaySinh; }
        public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

        public String getSoDienThoai() { return soDienThoai; }
        public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    }

    public int getMaTK() { return maTK; }
    public void setMaTK(int maTK) { this.maTK = maTK; }

    public int getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(int maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public int getMaHo() { return maHo; }
    public void setMaHo(int maHo) { this.maHo = maHo; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getDiaChiPhong() { return diaChiPhong; }
    public void setDiaChiPhong(String diaChiPhong) { this.diaChiPhong = diaChiPhong; }

    public int getTang() { return tang; }
    public void setTang(int tang) { this.tang = tang; }

    public BigDecimal getDienTich() { return dienTich; }
    public void setDienTich(BigDecimal dienTich) { this.dienTich = dienTich; }

    public String getSoHoKhau() { return soHoKhau; }
    public void setSoHoKhau(String soHoKhau) { this.soHoKhau = soHoKhau; }

    public LocalDate getNgayDangKy() { return ngayDangKy; }
    public void setNgayDangKy(LocalDate ngayDangKy) { this.ngayDangKy = ngayDangKy; }

    public String getTrangThaiHo() { return trangThaiHo; }
    public void setTrangThaiHo(String trangThaiHo) { this.trangThaiHo = trangThaiHo; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getQuanHeChuHo() { return quanHeChuHo; }
    public void setQuanHeChuHo(String quanHeChuHo) { this.quanHeChuHo = quanHeChuHo; }

    public boolean isLaChuHo() { return laChuHo; }
    public void setLaChuHo(boolean laChuHo) { this.laChuHo = laChuHo; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public List<ThanhVienHo> getThanhVienTrongHo() { return thanhVienTrongHo; }
    public void setThanhVienTrongHo(List<ThanhVienHo> thanhVienTrongHo) { this.thanhVienTrongHo = thanhVienTrongHo; }
}

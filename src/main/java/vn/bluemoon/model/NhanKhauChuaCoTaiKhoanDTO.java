package vn.bluemoon.model;

/**
 * DTO phục vụ chọn cư dân chưa có tài khoản khi Admin cấp tài khoản (FT-11).
 */
public class NhanKhauChuaCoTaiKhoanDTO {
    private int maNhanKhau;
    private int maHo;
    private String maPhong;
    private String hoTen;
    private String cccd;
    private String soDienThoai;
    private boolean laChuHo;

    public int getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(int maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public int getMaHo() { return maHo; }
    public void setMaHo(int maHo) { this.maHo = maHo; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public boolean isLaChuHo() { return laChuHo; }
    public void setLaChuHo(boolean laChuHo) { this.laChuHo = laChuHo; }

    @Override
    public String toString() {
        String vaiTroHo = laChuHo ? "Chủ hộ" : "Thành viên";
        String idHint = (cccd != null && !cccd.isBlank()) ? "CCCD: " + cccd : "SĐT: " + (soDienThoai != null ? soDienThoai : "-");
        return maPhong + " - " + hoTen + " (" + vaiTroHo + ", " + idHint + ")";
    }
}

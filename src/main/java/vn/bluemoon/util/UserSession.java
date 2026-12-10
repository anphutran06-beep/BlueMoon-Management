package vn.bluemoon.util;

/**
 * Lưu thông tin phiên đăng nhập hiện tại của người dùng trong toàn bộ ứng dụng.
 */
public class UserSession {
    private static UserSession instance;

    private int maTK;
    private String tenDangNhap;
    private String hoTen;
    private String vaiTro; // ADMIN, NHAN_VIEN, CU_DAN
    private String soDienThoai;
    private Integer maNhanKhau;
    private Integer maHo;
    private String maPhong;

    private UserSession() {
        clearSession();
    }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setUser(int maTK, String tenDangNhap, String hoTen, String vaiTro) {
        setUser(maTK, tenDangNhap, hoTen, vaiTro, null, null, null, null);
    }

    public void setUser(int maTK, String tenDangNhap, String hoTen, String vaiTro,
                        String soDienThoai, Integer maNhanKhau, Integer maHo, String maPhong) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
        this.soDienThoai = soDienThoai;
        this.maNhanKhau = maNhanKhau;
        this.maHo = maHo;
        this.maPhong = maPhong;
    }

    public void setResidentContext(Integer maNhanKhau, Integer maHo, String maPhong) {
        this.maNhanKhau = maNhanKhau;
        this.maHo = maHo;
        this.maPhong = maPhong;
    }

    public void clearSession() {
        this.maTK = 0;
        this.tenDangNhap = null;
        this.hoTen = null;
        this.vaiTro = null;
        this.soDienThoai = null;
        this.maNhanKhau = null;
        this.maHo = null;
        this.maPhong = null;
    }

    public int getMaTK() { return maTK; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }
    public String getSoDienThoai() { return soDienThoai; }
    public Integer getMaNhanKhau() { return maNhanKhau; }
    public Integer getMaHo() { return maHo; }
    public String getMaPhong() { return maPhong; }

    public boolean isLoggedIn() {
        return maTK > 0 && vaiTro != null && !vaiTro.isBlank();
    }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(vaiTro); }
    public boolean isNhanVien() { return "NHAN_VIEN".equalsIgnoreCase(vaiTro); }
    public boolean isCuDan() { return "CU_DAN".equalsIgnoreCase(vaiTro); }
}

package vn.bluemoon.util;

public class UserSession {
    private static UserSession instance;

    private int maTK;
    private String tenDangNhap;
    private String hoTen;
    private String vaiTro; // ADMIN, NHAN_VIEN, CU_DAN

    // Mặc định khởi tạo quyền ADMIN tạm để cả nhóm test màn hình ngay
    private UserSession() {
        this.maTK = 1;
        this.tenDangNhap = "admin";
        this.hoTen = "Ban Quản Lý BlueMoon (Dev Mode)";
        this.vaiTro = "ADMIN";
    }

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setUser(int maTK, String tenDangNhap, String hoTen, String vaiTro) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    public void clearSession() {
        this.maTK = 0;
        this.tenDangNhap = null;
        this.hoTen = null;
        this.vaiTro = null;
    }

    public int getMaTK() { return maTK; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(vaiTro); }
    public boolean isNhanVien() { return "NHAN_VIEN".equalsIgnoreCase(vaiTro); }
    public boolean isCuDan() { return "CU_DAN".equalsIgnoreCase(vaiTro); }
}
package vn.bluemoon.service;

import vn.bluemoon.model.NhanKhauChuaCoTaiKhoanDTO;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.repository.TaiKhoanRepository;
import vn.bluemoon.util.PasswordUtil;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Xử lý nghiệp vụ đăng nhập, đăng ký cư dân, đổi mật khẩu và đăng xuất (FT-11).
 */
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.-]{4,50}$");
    private final TaiKhoanRepository taiKhoanRepository;

    public AuthService() {
        this(new TaiKhoanRepository());
    }

    public AuthService(TaiKhoanRepository taiKhoanRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
    }

    public TaiKhoan login(String tenDangNhap, String matKhau) throws SQLException {
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập.");
        }
        if (matKhau == null || matKhau.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu.");
        }

        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(tenDangNhap.trim());
        if (tk == null || !PasswordUtil.verifyPassword(matKhau, tk.getMatKhauHash())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }
        if (!tk.isTrangThai()) {
            throw new IllegalStateException("Tài khoản đã bị khóa. Vui lòng liên hệ Ban Quản Lý.");
        }

        UserSession.getInstance().setUser(
                tk.getMaTK(),
                tk.getTenDangNhap(),
                tk.getHoTen(),
                tk.getVaiTro(),
                tk.getSoDienThoai(),
                tk.getMaNhanKhau(),
                tk.getMaHo(),
                tk.getMaPhong()
        );
        return tk;
    }

    /**
     * Đăng ký tài khoản Cổng cư dân và tự động xác minh, liên kết với nhân khẩu hợp lệ.
     */
    public TaiKhoan registerResident(String tenDangNhap,
                                     String matKhau,
                                     String xacNhanMatKhau,
                                     String hoTen,
                                     String soDienThoai,
                                     String maPhong,
                                     String cccdHoacSdt) throws SQLException {
        validateUsername(tenDangNhap);
        PasswordUtil.validatePassword(matKhau);
        if (!matKhau.equals(xacNhanMatKhau)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (hoTen == null || hoTen.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên đầy đủ.");
        }
        if (maPhong == null || maPhong.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã phòng (VD: P101) để xác minh cư dân.");
        }
        if (cccdHoacSdt == null || cccdHoacSdt.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập CCCD hoặc SĐT đã đăng ký với Ban Quản Lý.");
        }

        String normalizedUsername = tenDangNhap.trim();
        if (taiKhoanRepository.existsByTenDangNhap(normalizedUsername)) {
            throw new IllegalArgumentException("Tên đăng nhập '" + normalizedUsername + "' đã tồn tại.");
        }

        NhanKhauChuaCoTaiKhoanDTO match = taiKhoanRepository.findNhanKhauMatchForRegister(maPhong, cccdHoacSdt);
        if (match == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy cư dân chưa có tài khoản khớp với Phòng " + maPhong.trim().toUpperCase()
                            + " và CCCD/SĐT vừa nhập. Vui lòng liên hệ Ban Quản Lý để được hỗ trợ.");
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(normalizedUsername);
        tk.setMatKhauHash(PasswordUtil.hashPassword(matKhau));
        tk.setHoTen(hoTen.trim());
        tk.setSoDienThoai(soDienThoai != null && !soDienThoai.isBlank() ? soDienThoai.trim() : match.getSoDienThoai());
        tk.setVaiTro(RoleGuard.ROLE_CU_DAN);
        tk.setTrangThai(true);

        int maTK = taiKhoanRepository.insertTaiKhoanAndOptionalLinkNhanKhau(tk, match.getMaNhanKhau());
        tk.setMaTK(maTK);
        tk.setMaNhanKhau(match.getMaNhanKhau());
        tk.setMaHo(match.getMaHo());
        tk.setMaPhong(match.getMaPhong());
        return tk;
    }

    public void changePassword(int maTK, String matKhauCu, String matKhauMoi, String xacNhanMatKhauMoi) throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireLoggedIn(session);
        if (session.getMaTK() != maTK) {
            throw new SecurityException("Bạn chỉ được phép đổi mật khẩu của chính mình.");
        }
        if (matKhauCu == null || matKhauCu.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        PasswordUtil.validatePassword(matKhauMoi);
        if (!matKhauMoi.equals(xacNhanMatKhauMoi)) {
            throw new IllegalArgumentException("Mật khẩu mới và xác nhận mật khẩu không khớp.");
        }
        if (matKhauMoi.equals(matKhauCu)) {
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }

        TaiKhoan tk = taiKhoanRepository.findById(maTK);
        if (tk == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }
        if (!PasswordUtil.verifyPassword(matKhauCu, tk.getMatKhauHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác.");
        }

        String newHash = PasswordUtil.hashPassword(matKhauMoi);
        taiKhoanRepository.updateMatKhauHash(maTK, newHash);
    }

    public void logout() {
        UserSession.getInstance().clearSession();
    }

    public static void validateUsername(String tenDangNhap) {
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (!USERNAME_PATTERN.matcher(tenDangNhap.trim()).matches()) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 4-50 ký tự (chữ, số, '.', '_', '-').");
        }
    }
}

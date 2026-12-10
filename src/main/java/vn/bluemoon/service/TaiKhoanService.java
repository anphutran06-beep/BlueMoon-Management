package vn.bluemoon.service;

import vn.bluemoon.model.NhanKhauChuaCoTaiKhoanDTO;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.repository.TaiKhoanRepository;
import vn.bluemoon.util.PasswordUtil;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.sql.SQLException;
import java.util.List;

/**
 * Nghiệp vụ quản trị tài khoản dành riêng cho ADMIN (FT-11 & RBAC FT-09).
 */
public class TaiKhoanService {

    private final TaiKhoanRepository repository;

    public TaiKhoanService() {
        this(new TaiKhoanRepository());
    }

    public TaiKhoanService(TaiKhoanRepository repository) {
        this.repository = repository;
    }

    public List<TaiKhoan> layDanhSachTaiKhoan(String keyword, String vaiTro, Boolean trangThai) throws SQLException {
        RoleGuard.requireAdmin(UserSession.getInstance());
        return repository.findAllWithPhong(keyword, vaiTro, trangThai);
    }

    public List<NhanKhauChuaCoTaiKhoanDTO> layDanhSachNhanKhauChuaCoTaiKhoan() throws SQLException {
        RoleGuard.requireAdmin(UserSession.getInstance());
        return repository.findNhanKhauChuaCoTaiKhoan();
    }

    public int capTaiKhoan(String tenDangNhap,
                           String matKhau,
                           String hoTen,
                           String soDienThoai,
                           String vaiTro,
                           Integer maNhanKhau) throws SQLException {
        RoleGuard.requireAdmin(UserSession.getInstance());
        AuthService.validateUsername(tenDangNhap);
        PasswordUtil.validatePassword(matKhau);

        if (hoTen == null || hoTen.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (!RoleGuard.isValidRole(vaiTro)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ (chỉ chấp nhận ADMIN, NHAN_VIEN, CU_DAN).");
        }

        String normalizedUsername = tenDangNhap.trim();
        if (repository.existsByTenDangNhap(normalizedUsername)) {
            throw new IllegalArgumentException("Tên đăng nhập '" + normalizedUsername + "' đã tồn tại.");
        }

        String normalizedRole = vaiTro.trim().toUpperCase();
        Integer targetNhanKhau = RoleGuard.ROLE_CU_DAN.equals(normalizedRole) ? maNhanKhau : null;

        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(normalizedUsername);
        tk.setMatKhauHash(PasswordUtil.hashPassword(matKhau));
        tk.setHoTen(hoTen.trim());
        tk.setSoDienThoai(soDienThoai);
        tk.setVaiTro(normalizedRole);
        tk.setTrangThai(true);

        return repository.insertTaiKhoanAndOptionalLinkNhanKhau(tk, targetNhanKhau);
    }

    public void capNhatTaiKhoan(int maTK, String hoTen, String soDienThoai, String vaiTro) throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireAdmin(session);

        if (hoTen == null || hoTen.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (!RoleGuard.isValidRole(vaiTro)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
        String normalizedRole = vaiTro.trim().toUpperCase();
        if (session.getMaTK() == maTK && !RoleGuard.ROLE_ADMIN.equals(normalizedRole)) {
            throw new IllegalArgumentException("Không thể tự hạ quyền tài khoản ADMIN đang đăng nhập.");
        }

        repository.updateThongTinTaiKhoan(maTK, hoTen, soDienThoai, normalizedRole);
    }

    public void doiTrangThaiKhoa(int maTK, boolean trangThaiMoi) throws SQLException {
        UserSession session = UserSession.getInstance();
        RoleGuard.requireAdmin(session);

        if (session.getMaTK() == maTK && !trangThaiMoi) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        repository.updateTrangThai(maTK, trangThaiMoi);
    }

    public void datLaiMatKhau(int maTK, String matKhauMoi) throws SQLException {
        RoleGuard.requireAdmin(UserSession.getInstance());
        PasswordUtil.validatePassword(matKhauMoi);
        repository.updateMatKhauHash(maTK, PasswordUtil.hashPassword(matKhauMoi));
    }

    public void ganNhanKhauChoTaiKhoan(int maTK, int maNhanKhau) throws SQLException {
        RoleGuard.requireAdmin(UserSession.getInstance());
        TaiKhoan tk = repository.findById(maTK);
        if (tk == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản #" + maTK);
        }
        if (!RoleGuard.ROLE_CU_DAN.equalsIgnoreCase(tk.getVaiTro())) {
            throw new IllegalArgumentException("Chỉ tài khoản vai trò CU_DAN mới được gắn với nhân khẩu căn hộ.");
        }
        repository.linkNhanKhauToTaiKhoan(maTK, maNhanKhau);
    }
}

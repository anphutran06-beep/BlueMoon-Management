package vn.bluemoon.util;

/**
 * Bộ kiểm tra phân quyền RBAC (FT-09) và chống truy cập chéo dữ liệu giữa các cư dân.
 */
public final class RoleGuard {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_NHAN_VIEN = "NHAN_VIEN";
    public static final String ROLE_CU_DAN = "CU_DAN";

    public enum Module {
        TONG_QUAN,
        PHONG,
        CU_DAN,
        KHOAN_THU,
        THU_TIEN,
        TAI_KHOAN_QUAN_TRI,
        CONG_CU_DAN,
        DOI_MAT_KHAU
    }

    private RoleGuard() {
    }

    public static boolean isValidRole(String vaiTro) {
        return ROLE_ADMIN.equalsIgnoreCase(vaiTro)
                || ROLE_NHAN_VIEN.equalsIgnoreCase(vaiTro)
                || ROLE_CU_DAN.equalsIgnoreCase(vaiTro);
    }

    public static boolean canAccessModule(String vaiTro, Module module) {
        if (vaiTro == null || vaiTro.isBlank() || module == null) {
            return false;
        }
        String normalized = vaiTro.trim().toUpperCase();
        return switch (module) {
            case TONG_QUAN, PHONG, CU_DAN, KHOAN_THU, THU_TIEN ->
                    ROLE_ADMIN.equals(normalized) || ROLE_NHAN_VIEN.equals(normalized);
            case TAI_KHOAN_QUAN_TRI ->
                    ROLE_ADMIN.equals(normalized);
            case CONG_CU_DAN ->
                    ROLE_CU_DAN.equals(normalized);
            case DOI_MAT_KHAU ->
                    ROLE_ADMIN.equals(normalized)
                            || ROLE_NHAN_VIEN.equals(normalized)
                            || ROLE_CU_DAN.equals(normalized);
        };
    }

    public static void requireLoggedIn(UserSession session) {
        if (session == null || !session.isLoggedIn()) {
            throw new SecurityException("Phiên làm việc chưa được xác thực. Vui lòng đăng nhập.");
        }
    }

    public static void requireAdmin(UserSession session) {
        requireLoggedIn(session);
        if (!session.isAdmin()) {
            throw new SecurityException("Truy cập bị từ chối: Chức năng này chỉ dành cho Quản trị viên (ADMIN).");
        }
    }

    public static void requireStaffOrAdmin(UserSession session) {
        requireLoggedIn(session);
        if (!session.isAdmin() && !session.isNhanVien()) {
            throw new SecurityException("Truy cập bị từ chối: Tài khoản cư dân không được phép truy cập trang quản trị.");
        }
    }

    public static void requireModuleAccess(UserSession session, Module module) {
        requireLoggedIn(session);
        if (!canAccessModule(session.getVaiTro(), module)) {
            throw new SecurityException("Truy cập bị từ chối: Vai trò " + session.getVaiTro()
                    + " không có quyền mở phân hệ " + module.name() + ".");
        }
    }

    /**
     * Chặn truy cập chéo: cư dân chỉ được xem dữ liệu thuộc đúng MaHo của mình.
     */
    public static void requireOwnHousehold(UserSession session, int targetMaHo) {
        requireLoggedIn(session);
        if (session.isCuDan()) {
            if (session.getMaHo() == null || session.getMaHo() != targetMaHo) {
                throw new SecurityException("Truy cập bị từ chối: Bạn chỉ được xem thông tin phòng/hóa đơn của chính mình.");
            }
        } else if (!session.isAdmin() && !session.isNhanVien()) {
            throw new SecurityException("Truy cập bị từ chối: Vai trò không hợp lệ.");
        }
    }
}

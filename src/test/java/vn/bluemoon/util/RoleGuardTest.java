package vn.bluemoon.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.repository.CongCuDanRepository;
import vn.bluemoon.repository.TaiKhoanRepository;
import vn.bluemoon.service.CongCuDanService;
import vn.bluemoon.service.TaiKhoanService;

import static org.junit.jupiter.api.Assertions.*;

class RoleGuardTest {

    @AfterEach
    void cleanupSession() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void adminHasFullAdminAccess() {
        UserSession session = UserSession.getInstance();
        session.setUser(1, "admin", "Admin", "ADMIN");

        assertDoesNotThrow(() -> RoleGuard.requireAdmin(session));
        assertDoesNotThrow(() -> RoleGuard.requireStaffOrAdmin(session));
        assertDoesNotThrow(() -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.TAI_KHOAN_QUAN_TRI));
        assertDoesNotThrow(() -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.THU_TIEN));
    }

    @Test
    void nhanVienCannotAccessAdminAccountManagement() {
        UserSession session = UserSession.getInstance();
        session.setUser(2, "nhanvien01", "Kế toán", "NHAN_VIEN");

        assertDoesNotThrow(() -> RoleGuard.requireStaffOrAdmin(session));
        assertDoesNotThrow(() -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.THU_TIEN));
        assertThrows(SecurityException.class, () -> RoleGuard.requireAdmin(session));
        assertThrows(SecurityException.class,
                () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.TAI_KHOAN_QUAN_TRI));
    }

    @Test
    void cuDanBlockedFromAllAdminModulesAndCrossRoomAccess() {
        UserSession session = UserSession.getInstance();
        session.setUser(3, "cudan_p101", "Nguyễn Văn Hùng", "CU_DAN", "0912345678", 1, 1, "P101");

        assertDoesNotThrow(() -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.CONG_CU_DAN));
        assertDoesNotThrow(() -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.DOI_MAT_KHAU));
        assertDoesNotThrow(() -> RoleGuard.requireOwnHousehold(session, 1));

        assertThrows(SecurityException.class, () -> RoleGuard.requireStaffOrAdmin(session));
        assertThrows(SecurityException.class, () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.PHONG));
        assertThrows(SecurityException.class, () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.CU_DAN));
        assertThrows(SecurityException.class, () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.KHOAN_THU));
        assertThrows(SecurityException.class, () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.THU_TIEN));
        assertThrows(SecurityException.class, () -> RoleGuard.requireModuleAccess(session, RoleGuard.Module.TAI_KHOAN_QUAN_TRI));

        // Chặn truy cập chéo hộ/phòng khác
        assertThrows(SecurityException.class, () -> RoleGuard.requireOwnHousehold(session, 2));
    }

    @Test
    void serviceLayerBlocksCrossAccessAndUnauthorizedProvisioning() {
        UserSession session = UserSession.getInstance();
        session.setUser(3, "cudan_p101", "Nguyễn Văn Hùng", "CU_DAN", "0912345678", 1, 1, "P101");

        TaiKhoanService taiKhoanService = new TaiKhoanService(new TaiKhoanRepository());
        assertThrows(SecurityException.class,
                () -> taiKhoanService.layDanhSachTaiKhoan("", "ALL", null));

        CongCuDanRepository stubRepo = new CongCuDanRepository() {
            @Override
            public boolean isHoaDonOwnedByMaTK(int maTK, int maHD) {
                return maTK == 3 && maHD == 100;
            }
        };
        CongCuDanService congCuDanService = new CongCuDanService(stubRepo);
        assertThrows(SecurityException.class,
                () -> congCuDanService.layChiTietHoaDonTheoPhien(session, 999));
    }
}

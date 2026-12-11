package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.repository.TaiKhoanRepository;
import vn.bluemoon.util.PasswordUtil;
import vn.bluemoon.util.UserSession;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TaiKhoanService.
 * Uses a fake repository so these tests do not access SQL Server.
 */
class TaiKhoanServiceTest {

    private FakeTaiKhoanRepository fakeRepository;
    private TaiKhoanService taiKhoanService;
    private UserSession session;

    @BeforeEach
    void setUp() {
        session = UserSession.getInstance();
        session.clearSession();
        session.setUser(1, "admin", "Administrator", "ADMIN");

        fakeRepository = new FakeTaiKhoanRepository();
        taiKhoanService = new TaiKhoanService(fakeRepository);
    }

    @AfterEach
    void tearDown() {
        session.clearSession();
    }

    @Test
    @DisplayName("TC_TK_01 - Admin lấy danh sách tài khoản")
    void layDanhSachTaiKhoanKhiLaAdmin() throws Exception {
        fakeRepository.accounts.add(createAccount(2, "nhanvien01", "NHAN_VIEN"));

        var result = taiKhoanService.layDanhSachTaiKhoan("", "ALL", null);

        assertEquals(1, result.size());
        assertEquals("nhanvien01", result.get(0).getTenDangNhap());
    }

    @Test
    @DisplayName("TC_TK_02 - Người chưa đăng nhập không được xem danh sách tài khoản")
    void tuChoiXemDanhSachKhiChuaDangNhap() {
        session.clearSession();

        assertThrows(SecurityException.class,
                () -> taiKhoanService.layDanhSachTaiKhoan("", "ALL", null));
    }

    @Test
    @DisplayName("TC_TK_03 - Cư dân không được xem danh sách quản trị tài khoản")
    void tuChoiXemDanhSachKhiLaCuDan() {
        session.setUser(10, "cudan01", "Cư dân", "CU_DAN");

        assertThrows(SecurityException.class,
                () -> taiKhoanService.layDanhSachTaiKhoan("", "ALL", null));
    }

    @Test
    @DisplayName("TC_TK_04 - Admin cấp tài khoản hợp lệ")
    void capTaiKhoanHopLe() throws Exception {
        int newId = taiKhoanService.capTaiKhoan(
                "nhanvien02", "123456", "Nhân viên thử nghiệm",
                "0900000000", "nhan_vien", null);

        assertEquals(100, newId);
        assertNotNull(fakeRepository.insertedAccount);
        assertEquals("nhanvien02", fakeRepository.insertedAccount.getTenDangNhap());
        assertEquals("NHAN_VIEN", fakeRepository.insertedAccount.getVaiTro());
        assertTrue(fakeRepository.insertedAccount.isTrangThai());
        assertTrue(PasswordUtil.verifyPassword(
                "123456", fakeRepository.insertedAccount.getMatKhauHash()));
        assertNull(fakeRepository.insertedResidentId);
    }

    @Test
    @DisplayName("TC_TK_05 - Không cấp tài khoản khi tên đăng nhập không hợp lệ")
    void tuChoiTenDangNhapKhongHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "abc", "123456", "Người dùng", null, "NHAN_VIEN", null));

        assertNull(fakeRepository.insertedAccount);
    }

    @Test
    @DisplayName("TC_TK_06 - Không cấp tài khoản khi mật khẩu quá ngắn")
    void tuChoiMatKhauQuaNgan() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "nhanvien03", "123", "Người dùng", null, "NHAN_VIEN", null));

        assertNull(fakeRepository.insertedAccount);
    }

    @Test
    @DisplayName("TC_TK_07 - Không cấp tài khoản khi họ tên để trống")
    void tuChoiHoTenTrong() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "nhanvien03", "123456", "  ", null, "NHAN_VIEN", null));

        assertNull(fakeRepository.insertedAccount);
    }

    @Test
    @DisplayName("TC_TK_08 - Không cấp tài khoản với vai trò không hợp lệ")
    void tuChoiVaiTroKhongHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "nhanvien03", "123456", "Người dùng", null, "SUPER_ADMIN", null));

        assertNull(fakeRepository.insertedAccount);
    }

    @Test
    @DisplayName("TC_TK_09 - Không cấp tài khoản khi tên đăng nhập đã tồn tại")
    void tuChoiTenDangNhapDaTonTai() {
        fakeRepository.usernameExists = true;

        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "admin", "123456", "Người dùng", null, "NHAN_VIEN", null));

        assertNull(fakeRepository.insertedAccount);
    }

    @Test
    @DisplayName("TC_TK_10 - Không cho phép cư dân thực hiện chức năng cấp tài khoản")
    void tuChoiCapTaiKhoanKhiLaCuDan() {
        session.setUser(10, "cudan01", "Cư dân", "CU_DAN");

        assertThrows(SecurityException.class,
                () -> taiKhoanService.capTaiKhoan(
                        "nhanvien04", "123456", "Người dùng", null, "NHAN_VIEN", null));
    }

    @Test
    @DisplayName("TC_TK_11 - Admin cập nhật thông tin tài khoản hợp lệ")
    void capNhatTaiKhoanHopLe() throws Exception {
        taiKhoanService.capNhatTaiKhoan(2, "Tên mới", "0911111111", "nhan_vien");

        assertEquals(2, fakeRepository.updatedAccountId);
        assertEquals("Tên mới", fakeRepository.updatedName);
        assertEquals("0911111111", fakeRepository.updatedPhone);
        assertEquals("NHAN_VIEN", fakeRepository.updatedRole);
    }

    @Test
    @DisplayName("TC_TK_12 - Không cho phép cập nhật tài khoản với họ tên trống")
    void tuChoiCapNhatHoTenTrong() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capNhatTaiKhoan(2, " ", null, "NHAN_VIEN"));

        assertEquals(0, fakeRepository.updatedAccountId);
    }

    @Test
    @DisplayName("TC_TK_13 - Admin không thể tự hạ quyền của chính mình")
    void tuChoiTuHaQuyenAdmin() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.capNhatTaiKhoan(1, "Administrator", null, "NHAN_VIEN"));

        assertEquals(0, fakeRepository.updatedAccountId);
    }

    @Test
    @DisplayName("TC_TK_14 - Admin không thể tự khóa tài khoản đang đăng nhập")
    void tuChoiTuKhoaTaiKhoan() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.doiTrangThaiKhoa(1, false));

        assertEquals(0, fakeRepository.updatedStatusAccountId);
    }

    @Test
    @DisplayName("TC_TK_15 - Admin khóa tài khoản khác")
    void khoaTaiKhoanKhac() throws Exception {
        taiKhoanService.doiTrangThaiKhoa(2, false);

        assertEquals(2, fakeRepository.updatedStatusAccountId);
        assertFalse(fakeRepository.updatedStatus);
    }

    @Test
    @DisplayName("TC_TK_16 - Admin đặt lại mật khẩu hợp lệ")
    void datLaiMatKhauHopLe() throws Exception {
        taiKhoanService.datLaiMatKhau(2, "newPassword123");

        assertEquals(2, fakeRepository.updatedPasswordAccountId);
        assertTrue(PasswordUtil.verifyPassword(
                "newPassword123", fakeRepository.updatedPasswordHash));
    }

    @Test
    @DisplayName("TC_TK_17 - Không đặt lại mật khẩu quá ngắn")
    void tuChoiDatLaiMatKhauQuaNgan() {
        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.datLaiMatKhau(2, "123"));

        assertEquals(0, fakeRepository.updatedPasswordAccountId);
    }

    @Test
    @DisplayName("TC_TK_18 - Chỉ tài khoản cư dân mới được gắn với nhân khẩu")
    void tuChoiGanNhanKhauChoTaiKhoanNhanVien() {
        fakeRepository.accountById = createAccount(2, "nhanvien01", "NHAN_VIEN");

        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.ganNhanKhauChoTaiKhoan(2, 200));

        assertEquals(0, fakeRepository.linkedAccountId);
    }

    @Test
    @DisplayName("TC_TK_19 - Gắn nhân khẩu cho tài khoản cư dân")
    void ganNhanKhauChoTaiKhoanCuDan() throws Exception {
        fakeRepository.accountById = createAccount(3, "cudan01", "CU_DAN");

        taiKhoanService.ganNhanKhauChoTaiKhoan(3, 200);

        assertEquals(3, fakeRepository.linkedAccountId);
        assertEquals(200, fakeRepository.linkedResidentId);
    }

    @Test
    @DisplayName("TC_TK_20 - Không gắn nhân khẩu khi tài khoản không tồn tại")
    void tuChoiGanNhanKhauChoTaiKhoanKhongTonTai() {
        fakeRepository.accountById = null;

        assertThrows(IllegalArgumentException.class,
                () -> taiKhoanService.ganNhanKhauChoTaiKhoan(999, 200));

        assertEquals(0, fakeRepository.linkedAccountId);
    }

    private TaiKhoan createAccount(int id, String username, String role) {
        TaiKhoan account = new TaiKhoan();
        account.setMaTK(id);
        account.setTenDangNhap(username);
        account.setHoTen("Tài khoản kiểm thử");
        account.setVaiTro(role);
        account.setTrangThai(true);
        return account;
    }

    /**
     * Fake repository: ghi nhận lời gọi của service, không kết nối database.
     */
    private static class FakeTaiKhoanRepository extends TaiKhoanRepository {
        private final java.util.List<TaiKhoan> accounts = new java.util.ArrayList<>();
        private boolean usernameExists;
        private TaiKhoan insertedAccount;
        private Integer insertedResidentId;
        private TaiKhoan accountById;
        private int updatedAccountId;
        private String updatedName;
        private String updatedPhone;
        private String updatedRole;
        private int updatedStatusAccountId;
        private boolean updatedStatus;
        private int updatedPasswordAccountId;
        private String updatedPasswordHash;
        private int linkedAccountId;
        private int linkedResidentId;

        @Override
        public java.util.List<TaiKhoan> findAllWithPhong(
                String keyword, String vaiTro, Boolean trangThai) {
            return accounts;
        }

        @Override
        public java.util.List<vn.bluemoon.model.NhanKhauChuaCoTaiKhoanDTO>
        findNhanKhauChuaCoTaiKhoan() {
            return java.util.Collections.emptyList();
        }

        @Override
        public boolean existsByTenDangNhap(String tenDangNhap) {
            return usernameExists || accounts.stream()
                    .anyMatch(account -> tenDangNhap.equals(account.getTenDangNhap()));
        }

        @Override
        public int insertTaiKhoanAndOptionalLinkNhanKhau(
                TaiKhoan taiKhoan, Integer maNhanKhau) {
            insertedAccount = taiKhoan;
            insertedResidentId = maNhanKhau;
            return 100;
        }

        @Override
        public void updateThongTinTaiKhoan(
                int maTK, String hoTen, String soDienThoai, String vaiTro) {
            updatedAccountId = maTK;
            updatedName = hoTen;
            updatedPhone = soDienThoai;
            updatedRole = vaiTro;
        }

        @Override
        public void updateTrangThai(int maTK, boolean trangThai) {
            updatedStatusAccountId = maTK;
            updatedStatus = trangThai;
        }

        @Override
        public void updateMatKhauHash(int maTK, String matKhauHash) {
            updatedPasswordAccountId = maTK;
            updatedPasswordHash = matKhauHash;
        }

        @Override
        public TaiKhoan findById(int maTK) {
            return accountById;
        }

        @Override
        public void linkNhanKhauToTaiKhoan(int maTK, int maNhanKhau) {
            linkedAccountId = maTK;
            linkedResidentId = maNhanKhau;
        }
    }
}

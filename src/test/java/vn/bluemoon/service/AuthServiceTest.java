package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.repository.TaiKhoanRepository;
import vn.bluemoon.util.PasswordUtil;
import vn.bluemoon.util.UserSession;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;
    private TaiKhoan taiKhoan;

    @BeforeEach
    void setUp() {
        UserSession.getInstance().clearSession();

        taiKhoan = new TaiKhoan();
        taiKhoan.setMaTK(1);
        taiKhoan.setTenDangNhap("admin");
        taiKhoan.setHoTen("Administrator");
        taiKhoan.setVaiTro("ADMIN");
        taiKhoan.setTrangThai(true);
        taiKhoan.setMatKhauHash(
                PasswordUtil.hashPassword("123456")
        );

        TaiKhoanRepository fakeRepository = new TaiKhoanRepository() {
            @Override
            public TaiKhoan findByTenDangNhap(String username) {
                if ("admin".equals(username)) {
                    return taiKhoan;
                }
                return null;
            }
        };

        authService = new AuthService(fakeRepository);
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void loginSuccess() throws Exception {
        TaiKhoan result = authService.login("admin", "123456");

        assertNotNull(result);
        assertEquals("admin", result.getTenDangNhap());
        assertTrue(UserSession.getInstance().isLoggedIn());
    }

    @Test
    void loginWrongPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("admin", "wrong123")
        );
    }

    @Test
    void loginUsernameNotFound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("unknown", "123456")
        );
    }

    @Test
    void loginEmptyUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("", "123456")
        );
    }

    @Test
    void loginEmptyPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("admin", "")
        );
    }

    @Test
    void loginLockedAccount() {
        taiKhoan.setTrangThai(false);

        assertThrows(
                IllegalStateException.class,
                () -> authService.login("admin", "123456")
        );
    }

    @Test
    void validateUsernameInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> AuthService.validateUsername("abc")
        );
    }

    @Test
    void validateUsernameValid() {
        assertDoesNotThrow(
                () -> AuthService.validateUsername("admin01")
        );
    }

    @Test
    void logoutSuccess() throws Exception {
        authService.login("admin", "123456");
        authService.logout();

        assertFalse(UserSession.getInstance().isLoggedIn());
    }
}

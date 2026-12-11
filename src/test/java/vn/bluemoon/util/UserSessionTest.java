package vn.bluemoon.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserSessionTest {
    private UserSession session;

    @BeforeEach
    void setUp() {
        session = UserSession.getInstance();
        session.clearSession();
    }

    @AfterEach
    void tearDown() {
        session.clearSession();
    }

    @Test
    void singletonReturnsSameInstance() {
        assertSame(session, UserSession.getInstance());
    }

    @Test
    void newSessionIsLoggedOut() {
        assertFalse(session.isLoggedIn());
        assertNull(session.getTenDangNhap());
        assertEquals(0, session.getMaTK());
    }

    @Test
    void setUserStoresBasicInformation() {
        session.setUser(3, "staff01", "Nguyen Van A", "NHAN_VIEN");

        assertTrue(session.isLoggedIn());
        assertEquals(3, session.getMaTK());
        assertEquals("staff01", session.getTenDangNhap());
        assertEquals("Nguyen Van A", session.getHoTen());
        assertTrue(session.isNhanVien());
    }

    @Test
    void setUserStoresResidentContext() {
        session.setUser(4, "resident01", "Tran Thi B", "CU_DAN",
                "0900000000", 21, 8, "P101");

        assertEquals("0900000000", session.getSoDienThoai());
        assertEquals(21, session.getMaNhanKhau());
        assertEquals(8, session.getMaHo());
        assertEquals("P101", session.getMaPhong());
        assertTrue(session.isCuDan());
    }

    @Test
    void setResidentContextUpdatesOnlyResidentFields() {
        session.setUser(4, "resident01", "Tran Thi B", "CU_DAN");
        session.setResidentContext(21, 8, "P101");

        assertEquals(4, session.getMaTK());
        assertEquals("resident01", session.getTenDangNhap());
        assertEquals(21, session.getMaNhanKhau());
        assertEquals(8, session.getMaHo());
        assertEquals("P101", session.getMaPhong());
    }

    @Test
    void clearSessionResetsAllFields() {
        session.setUser(4, "resident01", "Tran Thi B", "CU_DAN",
                "0900000000", 21, 8, "P101");

        session.clearSession();

        assertFalse(session.isLoggedIn());
        assertNull(session.getTenDangNhap());
        assertNull(session.getHoTen());
        assertNull(session.getVaiTro());
        assertNull(session.getSoDienThoai());
        assertNull(session.getMaNhanKhau());
        assertNull(session.getMaHo());
        assertNull(session.getMaPhong());
    }

    @Test
    void roleChecksAreCaseInsensitive() {
        session.setUser(1, "admin", "Admin", "admin");

        assertTrue(session.isAdmin());
        assertFalse(session.isNhanVien());
        assertFalse(session.isCuDan());
    }
}

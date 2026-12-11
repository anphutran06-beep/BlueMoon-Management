package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.repository.*;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SinhHoaDonServiceTest {
    private SinhHoaDonService service;

    @BeforeEach
    void setUp() {
        UserSession.getInstance().clearSession();
        service = new SinhHoaDonService(
                new ChiSoDienNuocRepository(),
                new DanhMucKhoanThuRepository(),
                new LichSuDonGiaRepository(),
                new HoaDonRepository(),
                new PhongRepository(),
                new HoGiaDinhRepository()
        );
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void generateForRoomRejectsBlankRoomCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonChoPhong(" ", 12, 2026, LocalDate.now()));
    }

    @Test
    void generateForRoomRejectsInvalidMonth() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonChoPhong("P101", 13, 2026, LocalDate.now()));
    }

    @Test
    void generateForRoomRejectsYearBefore2000() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonChoPhong("P101", 12, 1999, LocalDate.now()));
    }

    @Test
    void generateBatchRejectsInvalidPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonHangLoat(0, 2026, LocalDate.now()));
    }

    @Test
    void generateSelectedRoomsRequiresAtLeastOneRoom() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonChoCacPhong(
                        List.of(), 12, 2026, LocalDate.now(), null, Map.of()));
    }

    @Test
    void voluntaryFeeAmountCannotBeNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sinhHoaDonChoPhong(
                        "P101", 12, 2026, LocalDate.now(), null,
                        Map.of(1, new BigDecimal("-100"))));
    }
}

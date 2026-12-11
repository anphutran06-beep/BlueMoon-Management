package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.repository.DanhMucKhoanThuRepository;
import vn.bluemoon.repository.LichSuDonGiaRepository;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class KhoanThuServiceTest {
    private FakeDanhMucRepository danhMucRepository;
    private KhoanThuService service;

    @BeforeEach
    void setUp() {
        UserSession.getInstance().clearSession();
        danhMucRepository = new FakeDanhMucRepository();
        service = new KhoanThuService(danhMucRepository, new LichSuDonGiaRepository());
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void addFeeTrimsNameAndRoundsInitialPrice() throws SQLException {
        int id = service.themKhoanThu("  Phí vệ sinh  ", " tháng ", "CO_DINH",
                true, new BigDecimal("12500.456"), LocalDate.of(2026, 1, 1));

        assertEquals(10, id);
        assertEquals("Phí vệ sinh", danhMucRepository.inserted.getTenKhoanThu());
        assertEquals("tháng", danhMucRepository.inserted.getDonViTinh());
        assertEquals(new BigDecimal("12500.46"), danhMucRepository.initialPrice);
    }

    @Test
    void voluntaryFeeIsNeverMandatory() throws SQLException {
        service.themKhoanThu("Ủng hộ", "lần", "TU_NGUYEN",
                true, BigDecimal.ZERO, LocalDate.now());

        assertFalse(danhMucRepository.inserted.isBatBuoc());
    }

    @Test
    void addFeeRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.themKhoanThu(" ", "tháng", "CO_DINH", true,
                        BigDecimal.TEN, LocalDate.now()));
    }

    @Test
    void addFeeRejectsUnsupportedFeeType() {
        assertThrows(IllegalArgumentException.class,
                () -> service.themKhoanThu("Phí thử", "tháng", "UNKNOWN", true,
                        BigDecimal.TEN, LocalDate.now()));
    }

    @Test
    void addFeeRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> service.themKhoanThu("Phí thử", "tháng", "CO_DINH", true,
                        new BigDecimal("-1"), LocalDate.now()));
    }

    private static class FakeDanhMucRepository extends DanhMucKhoanThuRepository {
        private vn.bluemoon.model.DanhMucKhoanThu inserted;
        private BigDecimal initialPrice;

        @Override
        public boolean existsByTenKhoanThu(String name, Integer excludedId) {
            return false;
        }

        @Override
        public int insertWithInitialPrice(vn.bluemoon.model.DanhMucKhoanThu fee,
                                          BigDecimal price, LocalDate effectiveDate) {
            inserted = fee;
            initialPrice = price;
            return 10;
        }
    }
}

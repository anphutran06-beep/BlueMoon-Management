package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.model.HoaDonCuDanDTO;
import vn.bluemoon.repository.CongCuDanRepository;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CongCuDanServiceTest {
    private FakeCongCuDanRepository repository;
    private CongCuDanService service;

    @BeforeEach
    void setUp() {
        UserSession.getInstance().clearSession();
        repository = new FakeCongCuDanRepository();
        service = new CongCuDanService(repository);
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void residentCanLoadOwnInvoiceList() throws SQLException {
        UserSession.getInstance().setUser(7, "resident", "Resident", "CU_DAN");
        service.layDanhSachHoaDonCuaToi(2026, null);
        assertEquals(7, repository.requestedAccountId);
    }

    @Test
    void unauthenticatedUserCannotLoadInvoiceList() {
        assertThrows(SecurityException.class,
                () -> service.layDanhSachHoaDonCuaToi(2026, null));
    }

    @Test
    void unauthenticatedUserCannotLoadApartmentInformation() {
        assertThrows(SecurityException.class, () -> service.layThongTinCanHoCuaToi());
    }

    @Test
    void debtTotalIgnoresCancelledAndSettledInvoices() {
        HoaDonCuDanDTO unpaid = invoice("Chưa thanh toán", "100.00");
        HoaDonCuDanDTO partial = invoice("Thanh toán một phần", "50.00");
        HoaDonCuDanDTO cancelled = invoice("Đã hủy", "900.00");
        HoaDonCuDanDTO settled = invoice("Đã thanh toán", "0.00");

        BigDecimal total = service.tinhTongCongNo(List.of(unpaid, partial, cancelled, settled));

        assertEquals(new BigDecimal("150.00"), total);
    }

    @Test
    void debtTotalOfNullOrEmptyListIsZero() {
        assertEquals(BigDecimal.ZERO, service.tinhTongCongNo(null));
        assertEquals(BigDecimal.ZERO, service.tinhTongCongNo(List.of()));
    }

    @Test
    void formatVndHandlesNull() {
        assertEquals("0", service.formatVnd(null));
    }

    private HoaDonCuDanDTO invoice(String status, String debt) {
        HoaDonCuDanDTO dto = new HoaDonCuDanDTO();
        dto.setTrangThai(status);
        dto.setConNo(new BigDecimal(debt));
        return dto;
    }

    private static class FakeCongCuDanRepository extends CongCuDanRepository {
        private int requestedAccountId;

        @Override
        public List<HoaDonCuDanDTO> findHoaDonByMaTK(int maTK, Integer nam, String trangThai) {
            requestedAccountId = maTK;
            return List.of();
        }
    }
}

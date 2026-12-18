package vn.bluemoon.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DoanhThuThangTest {

    @Test
    void constructor_calculatesTotalRevenueFromCashAndTransfer() {
        DoanhThuThang dt = new DoanhThuThang(
                11, 2026,
                new BigDecimal("1000000"),
                new BigDecimal("2500000"),
                3
        );
        assertEquals(11, dt.getThang());
        assertEquals(2026, dt.getNam());
        assertEquals(new BigDecimal("1000000"), dt.getTienMat());
        assertEquals(new BigDecimal("2500000"), dt.getChuyenKhoan());
        assertEquals(new BigDecimal("3500000"), dt.getTongDoanhThu());
        assertEquals(3, dt.getSoGiaoDich());
        assertEquals("T11/2026", dt.getThangLabel());
    }

    @Test
    void constructor_handlesNullAmountsSafely() {
        DoanhThuThang dt = new DoanhThuThang(1, 2026, null, null, 0);
        assertEquals(BigDecimal.ZERO, dt.getTienMat());
        assertEquals(BigDecimal.ZERO, dt.getChuyenKhoan());
        assertEquals(BigDecimal.ZERO, dt.getTongDoanhThu());
        assertEquals("T01/2026", dt.getThangLabel());
    }
}

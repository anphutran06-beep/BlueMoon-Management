package vn.bluemoon.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class HoaDonSummaryTest {

    @Test
    void getKyHoaDon_padsSingleDigitMonth() {
        HoaDonSummary hd = new HoaDonSummary();
        hd.setThang(5);
        hd.setNam(2026);
        assertEquals("05/2026", hd.getKyHoaDon());
    }

    @Test
    void getKyHoaDon_keepsTwoDigitMonth() {
        HoaDonSummary hd = new HoaDonSummary();
        hd.setThang(11);
        hd.setNam(2026);
        assertEquals("11/2026", hd.getKyHoaDon());
    }

    @Test
    void getSoNgayQuaHan_returnsPositiveDaysWhenPastDueAndUnpaid() {
        HoaDonSummary hd = new HoaDonSummary();
        hd.setHanChot(LocalDate.now().minusDays(12));
        hd.setConNo(new BigDecimal("1500000"));
        assertEquals(12, hd.getSoNgayQuaHan());
    }

    @Test
    void getSoNgayQuaHan_returnsZeroWhenDueTodayOrFuture() {
        HoaDonSummary hd = new HoaDonSummary();
        hd.setHanChot(LocalDate.now());
        hd.setConNo(new BigDecimal("500000"));
        assertEquals(0, hd.getSoNgayQuaHan());

        hd.setHanChot(LocalDate.now().plusDays(5));
        assertEquals(0, hd.getSoNgayQuaHan());
    }

    @Test
    void getSoNgayQuaHan_returnsZeroWhenPaidInFullOrMissingFields() {
        HoaDonSummary hd = new HoaDonSummary();
        hd.setHanChot(LocalDate.now().minusDays(30));
        hd.setConNo(BigDecimal.ZERO);
        assertEquals(0, hd.getSoNgayQuaHan());

        hd.setConNo(null);
        assertEquals(0, hd.getSoNgayQuaHan());

        hd.setConNo(new BigDecimal("100000"));
        hd.setHanChot(null);
        assertEquals(0, hd.getSoNgayQuaHan());
    }
}

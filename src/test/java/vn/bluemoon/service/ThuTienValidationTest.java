package vn.bluemoon.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ThuTienValidationTest {

    private final ThuTienService service = new ThuTienService();

    @Test
    void confirmPayment_rejectsNullOrNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, null, "Tiền mặt", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, BigDecimal.ZERO, "Tiền mặt", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("-10000"), "Tiền mặt", null));
    }

    @Test
    void confirmPayment_rejectsInvalidPaymentMethod() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("500000"), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("500000"), "Thẻ tín dụng", null));
    }

    @Test
    void confirmPayment_requiresTransactionCodeForBankTransfer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("500000"), "Chuyển khoản", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("500000"), "Chuyển khoản", "   "));
    }
}

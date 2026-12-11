package vn.bluemoon.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ThuTienServiceTest {
    private final ThuTienService service = new ThuTienService();

    @Test
    void paymentRejectsNullAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, null, "Tiền mặt", null));
    }

    @Test
    void paymentRejectsZeroOrNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, BigDecimal.ZERO, "Tiền mặt", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, new BigDecimal("-1"), "Tiền mặt", null));
    }

    @Test
    void paymentRejectsUnsupportedMethod() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, BigDecimal.TEN, "Ví điện tử", null));
    }

    @Test
    void bankTransferRequiresTransactionCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.confirmPayment(1, BigDecimal.TEN, "Chuyển khoản", " "));
    }

    @Test
    void cashPaymentDoesNotRequireTransactionCode() {
        // Không gọi repository trong test này; kiểm tra nhánh xác thực dữ liệu đầu vào.
        assertDoesNotThrow(() -> {
            try {
                service.confirmPayment(1, BigDecimal.TEN, "Tiền mặt", null);
            } catch (java.sql.SQLException | IllegalStateException expectedWithoutDatabase) {
                // Dữ liệu đã qua validate; lỗi cấu hình/kết nối DB không thuộc phạm vi unit test này.
            }
        });
    }
}

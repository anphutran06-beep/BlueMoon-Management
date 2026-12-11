package vn.bluemoon.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.bluemoon.model.HoaDonSummary;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExportUtilTest {
    @TempDir
    Path tempDir;

    @Test
    void formatCurrencyReturnsZeroForNull() {
        assertEquals("0 đ", ExportUtil.formatCurrency(null));
    }

    @Test
    void formatCurrencyFormatsVietnameseDong() {
        assertEquals("1.234.567 đ", ExportUtil.formatCurrency(new BigDecimal("1234567")));
    }

    @Test
    void exportOverdueCsvWritesHeaderAndUtf8Bom() throws Exception {
        HoaDonSummary invoice = new HoaDonSummary();
        invoice.setMaHD(12);
        invoice.setMaPhong("P101");
        invoice.setTenChuHo("Nguyễn Văn A");
        invoice.setSoDienThoai("0900000000");
        invoice.setTongTien(new BigDecimal("500000"));
        invoice.setDaThanhToan(new BigDecimal("100000"));
        invoice.setConNo(new BigDecimal("400000"));
        invoice.setHanChot(LocalDate.of(2026, 12, 10));
        invoice.setTrangThai("Quá hạn");

        File output = tempDir.resolve("overdue.csv").toFile();
        ExportUtil.exportOverdueCsv(List.of(invoice), output);

        byte[] bytes = Files.readAllBytes(output.toPath());
        assertArrayEquals(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF},
                new byte[]{bytes[0], bytes[1], bytes[2]});
        String content = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(content.contains("MaHD,MaPhong,ChuHo"));
        assertTrue(content.contains("Nguyễn Văn A"));
        assertTrue(content.contains("P101"));
    }

    @Test
    void exportOverdueCsvEscapesCommaAndQuotes() throws Exception {
        HoaDonSummary invoice = new HoaDonSummary();
        invoice.setMaHD(13);
        invoice.setMaPhong("P102");
        invoice.setTenChuHo("Nguyễn, \"An\"");
        invoice.setTongTien(BigDecimal.ZERO);
        invoice.setDaThanhToan(BigDecimal.ZERO);
        invoice.setConNo(BigDecimal.ZERO);
        invoice.setTrangThai("Chưa thanh toán");

        File output = tempDir.resolve("escaped.csv").toFile();
        ExportUtil.exportOverdueCsv(List.of(invoice), output);

        String content = Files.readString(output.toPath(), StandardCharsets.UTF_8);
        assertTrue(content.contains("\"Nguyễn, \"\"An\"\"\""));
    }
}

package vn.bluemoon.util;

import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.DoanhThuThang;
import vn.bluemoon.model.HoaDonSummary;
import vn.bluemoon.model.ThanhToanRecord;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ExportUtil {

    private static final Locale VI_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }
        NumberFormat nf = NumberFormat.getInstance(VI_LOCALE);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount) + " đ";
    }

    public static void exportReceiptHtml(
            HoaDonSummary hoaDon,
            List<ChiTietHoaDonItem> details,
            ThanhToanRecord payment,
            File outFile) throws IOException {

        StringBuilder rows = new StringBuilder();
        if (details != null && !details.isEmpty()) {
            int idx = 1;
            for (ChiTietHoaDonItem item : details) {
                rows.append("<tr>")
                        .append("<td>").append(idx++).append("</td>")
                        .append("<td>").append(escapeHtml(item.getTenKhoanThu())).append("</td>")
                        .append("<td class='num'>").append(item.getSoLuong()).append(" ").append(escapeHtml(item.getDonViTinh())).append("</td>")
                        .append("<td class='num'>").append(formatCurrency(item.getDonGiaApDung())).append("</td>")
                        .append("<td class='num'>").append(formatCurrency(item.getThanhTien())).append("</td>")
                        .append("</tr>");
            }
        } else {
            rows.append("<tr><td colspan='5' style='text-align:center;color:#64748B;'>Không có chi tiết khoản thu</td></tr>");
        }

        String paymentTime = payment != null && payment.getNgayThanhToan() != null
                ? payment.getNgayThanhToan().format(DATETIME_FMT) : "-";
        String paymentMethod = payment != null ? escapeHtml(payment.getHinhThuc()) : "-";
        String paymentTx = payment != null && payment.getMaGiaoDich() != null ? escapeHtml(payment.getMaGiaoDich()) : "-";
        String paymentAmount = payment != null ? formatCurrency(payment.getSoTien()) : formatCurrency(hoaDon.getDaThanhToan());
        String receiptCode = payment != null ? "BL-" + payment.getMaThanhToan() : "HD-" + hoaDon.getMaHD();
        String staffName = UserSession.getInstance().getHoTen() != null
                ? escapeHtml(UserSession.getInstance().getHoTen()) : "Ban Quản Lý BlueMoon";

        String html = """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                  <meta charset="UTF-8">
                  <title>Biên lai thu tiền - %s</title>
                  <style>
                    body { font-family: Arial, sans-serif; color: #0F172A; margin: 32px; }
                    .box { max-width: 760px; margin: auto; border: 1px solid #CBD5E1; padding: 28px; border-radius: 8px; }
                    .header { display: flex; justify-content: space-between; border-bottom: 2px solid #1E293B; padding-bottom: 12px; }
                    h1 { margin: 0; font-size: 20px; color: #1E293B; }
                    .meta { margin: 16px 0; line-height: 1.7; font-size: 14px; }
                    table { width: 100%%; border-collapse: collapse; margin-top: 12px; font-size: 14px; }
                    th, td { border: 1px solid #CBD5E1; padding: 8px 10px; text-align: left; }
                    th { background: #F1F5F9; }
                    .num { text-align: right; }
                    .summary { margin-top: 16px; text-align: right; font-size: 15px; line-height: 1.8; }
                    .sign { display: flex; justify-content: space-between; margin-top: 36px; text-align: center; font-size: 14px; }
                    @media print { .no-print { display: none; } body { margin: 0; } .box { border: none; } }
                  </style>
                </head>
                <body>
                  <div class="box">
                    <div class="header">
                      <div>
                        <h1>CHUNG CƯ BLUEMOON</h1>
                        <div>Ban Quản Lý Vận Hành</div>
                      </div>
                      <div style="text-align:right">
                        <strong>BIÊN LAI THU TIỀN</strong><br/>
                        Mã biên lai: %s<br/>
                        Mã hóa đơn: #%d
                      </div>
                    </div>
                    <div class="meta">
                      <strong>Căn hộ / Phòng:</strong> %s &nbsp;|&nbsp;
                      <strong>Chủ hộ:</strong> %s &nbsp;|&nbsp;
                      <strong>SĐT:</strong> %s<br/>
                      <strong>Kỳ hóa đơn:</strong> %s &nbsp;|&nbsp;
                      <strong>Trạng thái:</strong> %s<br/>
                      <strong>Hình thức thu:</strong> %s &nbsp;|&nbsp;
                      <strong>Mã giao dịch:</strong> %s &nbsp;|&nbsp;
                      <strong>Thời gian thu:</strong> %s
                    </div>
                    <table>
                      <thead>
                        <tr><th>#</th><th>Khoản thu</th><th class="num">Số lượng</th><th class="num">Đơn giá</th><th class="num">Thành tiền</th></tr>
                      </thead>
                      <tbody>%s</tbody>
                    </table>
                    <div class="summary">
                      <div>Tổng tiền hóa đơn: <strong>%s</strong></div>
                      <div>Số tiền thu lần này: <strong>%s</strong></div>
                      <div>Đã thanh toán lũy kế: <strong>%s</strong></div>
                      <div>Còn nợ: <strong>%s</strong></div>
                    </div>
                    <div class="sign">
                      <div><strong>Người nộp tiền</strong><br/><br/><br/>%s</div>
                      <div><strong>Người thu tiền</strong><br/><br/><br/>%s</div>
                    </div>
                    <div class="no-print" style="margin-top:20px;text-align:center;">
                      <button onclick="window.print()" style="padding:8px 18px;cursor:pointer;">In / Lưu PDF</button>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                escapeHtml(receiptCode),
                escapeHtml(receiptCode),
                hoaDon.getMaHD(),
                escapeHtml(hoaDon.getMaPhong()),
                escapeHtml(hoaDon.getTenChuHo()),
                escapeHtml(hoaDon.getSoDienThoai()),
                escapeHtml(hoaDon.getKyHoaDon()),
                escapeHtml(hoaDon.getTrangThai()),
                paymentMethod,
                paymentTx,
                escapeHtml(paymentTime),
                rows.toString(),
                formatCurrency(hoaDon.getTongTien()),
                paymentAmount,
                formatCurrency(hoaDon.getDaThanhToan()),
                formatCurrency(hoaDon.getConNo()),
                escapeHtml(hoaDon.getTenChuHo()),
                staffName
        );

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
            writer.write(html);
        }
    }

    public static void exportOverdueCsv(List<HoaDonSummary> list, File outFile) throws IOException {
        try (BufferedWriter writer = createUtf8BomWriter(outFile)) {
            writer.write("MaHD,MaPhong,ChuHo,SoDienThoai,KyHoaDon,TongTien,DaThanhToan,ConNo,HanChot,SoNgayQuaHan,TrangThai\n");
            for (HoaDonSummary hd : list) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%d,%s\n",
                        hd.getMaHD(),
                        csvCell(hd.getMaPhong()),
                        csvCell(hd.getTenChuHo()),
                        csvCell(hd.getSoDienThoai()),
                        csvCell(hd.getKyHoaDon()),
                        hd.getTongTien() != null ? hd.getTongTien().toPlainString() : "0",
                        hd.getDaThanhToan() != null ? hd.getDaThanhToan().toPlainString() : "0",
                        hd.getConNo() != null ? hd.getConNo().toPlainString() : "0",
                        hd.getHanChot() != null ? hd.getHanChot().format(DATE_FMT) : "",
                        hd.getSoNgayQuaHan(),
                        csvCell(hd.getTrangThai())));
            }
        }
    }

    public static void exportRevenueCsv(int nam, List<DoanhThuThang> list, File outFile) throws IOException {
        try (BufferedWriter writer = createUtf8BomWriter(outFile)) {
            writer.write("Nam,Thang,TienMat,ChuyenKhoan,TongDoanhThu,SoGiaoDich\n");
            for (DoanhThuThang dt : list) {
                writer.write(String.format("%d,%d,%s,%s,%s,%d\n",
                        nam,
                        dt.getThang(),
                        dt.getTienMat().toPlainString(),
                        dt.getChuyenKhoan().toPlainString(),
                        dt.getTongDoanhThu().toPlainString(),
                        dt.getSoGiaoDich()));
            }
        }
    }

    private static BufferedWriter createUtf8BomWriter(File outFile) throws IOException {
        FileOutputStream fos = new FileOutputStream(outFile);
        fos.write(0xEF);
        fos.write(0xBB);
        fos.write(0xBF);
        return new BufferedWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8));
    }

    private static String csvCell(String val) {
        if (val == null) {
            return "";
        }
        String escaped = val.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private static String escapeHtml(String val) {
        if (val == null) {
            return "";
        }
        return val.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}

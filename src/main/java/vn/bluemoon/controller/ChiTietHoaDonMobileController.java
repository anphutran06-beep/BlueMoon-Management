package vn.bluemoon.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import vn.bluemoon.model.*;
import vn.bluemoon.service.CongCuDanService;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Hiển thị chi tiết hóa đơn tương thích màn hình điện thoại (FT-06, FT-07).
 */
public class ChiTietHoaDonMobileController {

    private final CongCuDanService service = new CongCuDanService();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Label lblHeaderTitle;
    @FXML private Label lblKyHoaDon;
    @FXML private Label lblTrangThaiBadge;
    @FXML private Label lblPhongChuHo;
    @FXML private Label lblHanChot;
    @FXML private Label lblTongTien;
    @FXML private Label lblDaThanhToan;
    @FXML private Label lblConNo;

    @FXML private VBox boxChiSoDienNuoc;
    @FXML private Label lblDienChiSo;
    @FXML private Label lblNuocChiSo;
    @FXML private Label lblNgayChot;

    @FXML private VBox boxKhoanThuList;
    @FXML private VBox boxThanhToanList;

    public void setData(ChiTietHoaDonDayDuDTO data) {
        if (data == null || data.getHoaDon() == null) {
            return;
        }
        HoaDonCuDanDTO hd = data.getHoaDon();
        lblHeaderTitle.setText("Hóa đơn #" + hd.getMaHD());
        lblKyHoaDon.setText(String.format("Kỳ %02d/%d", hd.getThang(), hd.getNam()));
        lblPhongChuHo.setText("Phòng " + hd.getMaPhong() + " • " + hd.getTenChuHo());
        lblHanChot.setText("Hạn thanh toán: " + (hd.getHanChot() != null ? hd.getHanChot().format(DATE_FMT) : "-"));
        lblTongTien.setText(service.formatVnd(hd.getTongTien()) + " đ");
        lblDaThanhToan.setText(service.formatVnd(hd.getDaThanhToan()) + " đ");
        lblConNo.setText(service.formatVnd(hd.getConNo()) + " đ");

        applyStatusBadge(lblTrangThaiBadge, hd.getTrangThai());

        renderChiSoDienNuoc(data.getChiSoDienNuoc());
        renderKhoanThu(data.getDanhSachKhoanThu());
        renderThanhToan(data.getLichSuThanhToan());
    }

    private void renderChiSoDienNuoc(ChiSoDienNuocDTO cs) {
        if (cs == null) {
            boxChiSoDienNuoc.setVisible(false);
            boxChiSoDienNuoc.setManaged(false);
            return;
        }
        boxChiSoDienNuoc.setVisible(true);
        boxChiSoDienNuoc.setManaged(true);
        lblDienChiSo.setText(String.format("• Điện: %d → %d (tiêu thụ %d kWh)",
                cs.getDienCu(), cs.getDienMoi(), cs.getSoDienTieuThu()));
        lblNuocChiSo.setText(String.format("• Nước: %d → %d (tiêu thụ %d m³)",
                cs.getNuocCu(), cs.getNuocMoi(), cs.getSoNuocTieuThu()));
        lblNgayChot.setText("Ngày chốt chỉ số: " + (cs.getNgayChot() != null ? cs.getNgayChot().format(DATE_FMT) : "-"));
    }

    private void renderKhoanThu(List<ChiTietHoaDonCuDanDTO> items) {
        boxKhoanThuList.getChildren().clear();
        if (items == null || items.isEmpty()) {
            Label empty = new Label("Chưa có dữ liệu chi tiết khoản thu cho hóa đơn này.");
            empty.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            empty.setWrapText(true);
            boxKhoanThuList.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            ChiTietHoaDonCuDanDTO item = items.get(i);
            VBox row = new VBox(3);

            HBox top = new HBox(8);
            top.setAlignment(Pos.CENTER_LEFT);
            Label lblName = new Label(item.getTenKhoanThu());
            lblName.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 13px;");
            lblName.setWrapText(true);
            lblName.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblName, Priority.ALWAYS);

            Label lblAmount = new Label(service.formatVnd(item.getThanhTien()) + " đ");
            lblAmount.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-font-size: 13px;");
            top.getChildren().addAll(lblName, lblAmount);

            String sl = item.getSoLuong() != null ? item.getSoLuong().stripTrailingZeros().toPlainString() : "0";
            String sub = String.format("%s %s × %s đ",
                    sl,
                    item.getDonViTinh() != null ? item.getDonViTinh() : "",
                    service.formatVnd(item.getDonGiaApDung()));
            Label lblSub = new Label(sub);
            lblSub.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

            row.getChildren().addAll(top, lblSub);
            boxKhoanThuList.getChildren().add(row);

            if (i < items.size() - 1) {
                boxKhoanThuList.getChildren().add(new Separator());
            }
        }
    }

    private void renderThanhToan(List<ThanhToanCuDanDTO> payments) {
        boxThanhToanList.getChildren().clear();
        if (payments == null || payments.isEmpty()) {
            Label empty = new Label("Chưa có giao dịch thanh toán nào cho hóa đơn này.");
            empty.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            empty.setWrapText(true);
            boxThanhToanList.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < payments.size(); i++) {
            ThanhToanCuDanDTO tt = payments.get(i);
            VBox row = new VBox(3);

            HBox top = new HBox(8);
            top.setAlignment(Pos.CENTER_LEFT);
            Label lblTitle = new Label("Biên lai #" + tt.getMaThanhToan() + " • " + tt.getHinhThuc());
            lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 12px;");
            lblTitle.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblTitle, Priority.ALWAYS);

            Label lblMoney = new Label("+" + service.formatVnd(tt.getSoTien()) + " đ");
            lblMoney.setStyle("-fx-font-weight: bold; -fx-text-fill: #15803D; -fx-font-size: 13px;");
            top.getChildren().addAll(lblTitle, lblMoney);

            String timeStr = tt.getNgayThanhToan() != null ? tt.getNgayThanhToan().format(DATETIME_FMT) : "-";
            String gd = (tt.getMaGiaoDich() != null && !tt.getMaGiaoDich().isBlank()) ? " • Mã GD: " + tt.getMaGiaoDich() : "";
            Label lblMeta = new Label(timeStr + gd + " • " + tt.getTrangThai());
            lblMeta.setFont(Font.font(11));
            lblMeta.setStyle("-fx-text-fill: #64748B;");
            lblMeta.setWrapText(true);

            row.getChildren().addAll(top, lblMeta);
            boxThanhToanList.getChildren().add(row);

            if (i < payments.size() - 1) {
                boxThanhToanList.getChildren().add(new Separator());
            }
        }
    }

    private void applyStatusBadge(Label badge, String trangThai) {
        badge.setText(trangThai != null ? trangThai : "");
        badge.getStyleClass().removeAll("badge-paid", "badge-unpaid", "badge-partial", "badge-overdue", "badge-cancelled");
        if ("Đã thanh toán".equalsIgnoreCase(trangThai)) {
            badge.getStyleClass().add("badge-paid");
        } else if ("Quá hạn".equalsIgnoreCase(trangThai)) {
            badge.getStyleClass().add("badge-overdue");
        } else if ("Thanh toán một phần".equalsIgnoreCase(trangThai)) {
            badge.getStyleClass().add("badge-partial");
        } else if ("Đã hủy".equalsIgnoreCase(trangThai)) {
            badge.getStyleClass().add("badge-cancelled");
        } else {
            badge.getStyleClass().add("badge-unpaid");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) lblHeaderTitle.getScene().getWindow();
        stage.close();
    }
}

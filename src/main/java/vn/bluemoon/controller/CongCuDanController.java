package vn.bluemoon.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import vn.bluemoon.model.*;
import vn.bluemoon.service.AuthService;
import vn.bluemoon.service.CongCuDanService;
import vn.bluemoon.util.UserSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Điều khiển Cổng cư dân & tra cứu lịch sử, chi tiết hóa đơn tương thích màn hình điện thoại (FT-06, FT-07).
 */
public class CongCuDanController {

    private final CongCuDanService service = new CongCuDanService();
    private final AuthService authService = new AuthService();

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private HBox boxPortalToolbar;
    @FXML private Button btnToggleViewport;
    @FXML private Button btnOpenPhoneWindow;
    @FXML private VBox mobileViewportContainer;

    @FXML private Label lblPhongTitle;
    @FXML private Label lblVaiTroBadge;
    @FXML private Label lblChuHoInfo;
    @FXML private Label lblPhongMeta;
    @FXML private Label lblTongCongNo;
    @FXML private Label lblSoHoaDonCho;

    @FXML private Button btnSegmentHoaDon;
    @FXML private Button btnSegmentThanhToan;
    @FXML private Button btnSegmentCanHo;

    @FXML private VBox boxHoaDonSection;
    @FXML private ComboBox<String> cbNamFilter;
    @FXML private ComboBox<String> cbTrangThaiFilter;
    @FXML private VBox cardsHoaDonContainer;

    @FXML private VBox boxThanhToanSection;
    @FXML private VBox cardsThanhToanContainer;

    @FXML private VBox boxCanHoSection;
    @FXML private Label lblCanHoChiTiet;
    @FXML private VBox cardsThanhVienContainer;
    @FXML private PasswordField txtPortalOldPass;
    @FXML private PasswordField txtPortalNewPass;
    @FXML private PasswordField txtPortalConfirmPass;
    @FXML private Label lblPortalPassMessage;

    private boolean isMobileWidthMode = true;
    private boolean initializedFilters = false;

    @FXML
    public void initialize() {
        UserSession session = UserSession.getInstance();
        lblVaiTroBadge.setText(session.getVaiTro() != null ? session.getVaiTro() : "CU_DAN");

        cbTrangThaiFilter.setItems(FXCollections.observableArrayList(
                "Tất cả", "Chưa thanh toán", "Quá hạn", "Thanh toán một phần", "Đã thanh toán"
        ));
        cbTrangThaiFilter.getSelectionModel().selectFirst();
        cbTrangThaiFilter.valueProperty().addListener((obs, o, n) -> {
            if (initializedFilters) {
                loadHoaDonCards();
            }
        });

        cbNamFilter.setItems(FXCollections.observableArrayList("Tất cả", "2026", "2025", "2024"));
        cbNamFilter.getSelectionModel().selectFirst();
        cbNamFilter.valueProperty().addListener((obs, o, n) -> {
            if (initializedFilters) {
                loadHoaDonCards();
            }
        });
        initializedFilters = true;

        loadAllData();
    }

    public void setStandalonePhoneMode(boolean phoneMode) {
        if (phoneMode) {
            boxPortalToolbar.setVisible(false);
            boxPortalToolbar.setManaged(false);
            mobileViewportContainer.setMaxWidth(Double.MAX_VALUE);
        }
    }

    @FXML
    private void handleReload() {
        loadAllData();
    }

    @FXML
    private void handleToggleViewport() {
        isMobileWidthMode = !isMobileWidthMode;
        if (isMobileWidthMode) {
            mobileViewportContainer.setMaxWidth(420.0);
            btnToggleViewport.setText("🖥 Mở rộng toàn chiều ngang");
        } else {
            mobileViewportContainer.setMaxWidth(Region.USE_COMPUTED_SIZE);
            btnToggleViewport.setText("📱 Khung Mobile (420px)");
        }
    }

    @FXML
    private void handleOpenMobileWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CongCuDanView.fxml"));
            Scene scene = new Scene(loader.load(), 410, 760);
            CongCuDanController popupCtrl = loader.getController();
            popupCtrl.setStandalonePhoneMode(true);

            Stage phoneStage = new Stage();
            phoneStage.setTitle("BlueMoon Mobile - Cổng Cư Dân");
            phoneStage.setWidth(410);
            phoneStage.setHeight(760);
            phoneStage.setMinWidth(360);
            phoneStage.setMinHeight(600);
            phoneStage.setScene(scene);
            phoneStage.show();
        } catch (IOException e) {
            showError("Không thể mở cửa sổ Mobile: " + e.getMessage());
        }
    }

    @FXML
    private void handleSelectHoaDonTab() {
        switchSegment(boxHoaDonSection, btnSegmentHoaDon);
    }

    @FXML
    private void handleSelectThanhToanTab() {
        switchSegment(boxThanhToanSection, btnSegmentThanhToan);
    }

    @FXML
    private void handleSelectCanHoTab() {
        switchSegment(boxCanHoSection, btnSegmentCanHo);
    }

    private void switchSegment(VBox activeBox, Button activeBtn) {
        VBox[] boxes = {boxHoaDonSection, boxThanhToanSection, boxCanHoSection};
        Button[] btns = {btnSegmentHoaDon, btnSegmentThanhToan, btnSegmentCanHo};
        for (VBox box : boxes) {
            boolean show = (box == activeBox);
            box.setVisible(show);
            box.setManaged(show);
        }
        for (Button btn : btns) {
            btn.getStyleClass().setAll(btn == activeBtn ? "mobile-segment-btn-active" : "mobile-segment-btn");
        }
    }

    private void loadAllData() {
        try {
            ThongTinCuDanDTO info = service.layThongTinCanHoCuaToi();
            renderThongTinCanHo(info);

            List<HoaDonCuDanDTO> allHoaDons = service.layDanhSachHoaDonCuaToi(null, "Tất cả");
            updateYearFilterOptions(allHoaDons);
            updateDebtSummary(allHoaDons);

            loadHoaDonCards();
            loadThanhToanCards();
        } catch (SecurityException | SQLException e) {
            showError("Lỗi tải dữ liệu Cổng cư dân: " + e.getMessage());
        }
    }

    private void renderThongTinCanHo(ThongTinCuDanDTO info) {
        UserSession session = UserSession.getInstance();
        if (info == null) {
            lblPhongTitle.setText("Chưa liên kết căn hộ");
            lblChuHoInfo.setText("Xin chào, " + (session.getHoTen() != null ? session.getHoTen() : ""));
            lblPhongMeta.setText("Tài khoản chưa được gắn với hồ sơ nhân khẩu nào. Vui lòng liên hệ Ban Quản Lý.");
            lblCanHoChiTiet.setText("Chưa có dữ liệu căn hộ liên kết.");
            cardsThanhVienContainer.getChildren().clear();
            return;
        }

        lblPhongTitle.setText("Căn hộ " + info.getMaPhong());
        lblChuHoInfo.setText(info.getHoTen() + (info.isLaChuHo() ? " (Chủ hộ)" : " (" + info.getQuanHeChuHo() + ")"));
        String dienTich = info.getDienTich() != null ? info.getDienTich().stripTrailingZeros().toPlainString() + " m²" : "-";
        lblPhongMeta.setText("Tầng " + info.getTang() + " • " + dienTich
                + " • Sổ HK: " + (info.getSoHoKhau() != null ? info.getSoHoKhau() : "-"));

        lblCanHoChiTiet.setText(String.format(
                "Phòng: %s (%s)\nTầng: %d • Diện tích: %s\nSố hộ khẩu: %s\nTrạng thái hộ: %s\nSĐT liên hệ: %s",
                info.getMaPhong(),
                info.getDiaChiPhong() != null ? info.getDiaChiPhong() : "Chung cư BlueMoon",
                info.getTang(),
                dienTich,
                info.getSoHoKhau() != null ? info.getSoHoKhau() : "-",
                info.getTrangThaiHo() != null ? info.getTrangThaiHo() : "-",
                info.getSoDienThoai() != null ? info.getSoDienThoai() : "-"
        ));

        cardsThanhVienContainer.getChildren().clear();
        for (ThongTinCuDanDTO.ThanhVienHo tv : info.getThanhVienTrongHo()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label lblTen = new Label("• " + tv.getHoTen()
                    + (tv.isLaChuHo() ? " (Chủ hộ)" : " (" + (tv.getQuanHeChuHo() != null ? tv.getQuanHeChuHo() : "Thành viên") + ")"));
            lblTen.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 12px;");
            lblTen.setWrapText(true);
            row.getChildren().add(lblTen);
            cardsThanhVienContainer.getChildren().add(row);
        }
    }

    private void updateYearFilterOptions(List<HoaDonCuDanDTO> allHoaDons) {
        Set<String> years = new LinkedHashSet<>();
        years.add("Tất cả");
        for (HoaDonCuDanDTO hd : allHoaDons) {
            years.add(String.valueOf(hd.getNam()));
        }
        String current = cbNamFilter.getValue();
        initializedFilters = false;
        cbNamFilter.setItems(FXCollections.observableArrayList(years));
        if (current != null && years.contains(current)) {
            cbNamFilter.setValue(current);
        } else {
            cbNamFilter.getSelectionModel().selectFirst();
        }
        initializedFilters = true;
    }

    private void updateDebtSummary(List<HoaDonCuDanDTO> allHoaDons) {
        BigDecimal tongNo = service.tinhTongCongNo(allHoaDons);
        long pendingCount = allHoaDons.stream()
                .filter(hd -> !"Đã hủy".equalsIgnoreCase(hd.getTrangThai()))
                .filter(hd -> hd.getConNo() != null && hd.getConNo().compareTo(BigDecimal.ZERO) > 0)
                .count();
        lblTongCongNo.setText(service.formatVnd(tongNo) + " VNĐ");
        lblSoHoaDonCho.setText(pendingCount + " hóa đơn chưa hoàn tất");
    }

    private void loadHoaDonCards() {
        cardsHoaDonContainer.getChildren().clear();
        try {
            String namVal = cbNamFilter.getValue();
            Integer nam = (namVal == null || "Tất cả".equals(namVal)) ? null : Integer.parseInt(namVal);
            String ttVal = cbTrangThaiFilter.getValue();

            List<HoaDonCuDanDTO> list = service.layDanhSachHoaDonCuaToi(nam, ttVal);
            if (list.isEmpty()) {
                cardsHoaDonContainer.getChildren().add(buildEmptyCard("Không có hóa đơn phù hợp với bộ lọc."));
                return;
            }
            for (HoaDonCuDanDTO hd : list) {
                cardsHoaDonContainer.getChildren().add(buildHoaDonCard(hd));
            }
        } catch (SecurityException | SQLException e) {
            cardsHoaDonContainer.getChildren().add(buildEmptyCard("Lỗi tải hóa đơn: " + e.getMessage()));
        }
    }

    private VBox buildHoaDonCard(HoaDonCuDanDTO hd) {
        VBox card = new VBox(8);
        card.getStyleClass().add("mobile-card");
        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(e -> openChiTietHoaDon(hd.getMaHD()));

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblKy = new Label(String.format("Hóa đơn kỳ %02d/%d (#%d)", hd.getThang(), hd.getNam(), hd.getMaHD()));
        lblKy.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F172A;");
        lblKy.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblKy, Priority.ALWAYS);

        Label badge = createStatusBadge(hd.getTrangThai());
        topRow.getChildren().addAll(lblKy, badge);

        HBox moneyRow = new HBox(12);
        VBox leftMoney = new VBox(2);
        leftMoney.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(leftMoney, Priority.ALWAYS);
        Label lblTongLabel = new Label("Tổng cộng");
        lblTongLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        Label lblTongVal = new Label(service.formatVnd(hd.getTongTien()) + " đ");
        lblTongVal.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-font-size: 14px;");
        leftMoney.getChildren().addAll(lblTongLabel, lblTongVal);

        VBox rightMoney = new VBox(2);
        rightMoney.setAlignment(Pos.CENTER_RIGHT);
        Label lblNoLabel = new Label("Còn nợ");
        lblNoLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        boolean conNo = hd.getConNo() != null && hd.getConNo().compareTo(BigDecimal.ZERO) > 0;
        Label lblNoVal = new Label(service.formatVnd(hd.getConNo()) + " đ");
        lblNoVal.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: "
                + (conNo ? "#DC2626;" : "#16A34A;"));
        rightMoney.getChildren().addAll(lblNoLabel, lblNoVal);
        moneyRow.getChildren().addAll(leftMoney, rightMoney);

        HBox footerRow = new HBox(8);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        String hanChot = hd.getHanChot() != null ? hd.getHanChot().format(DATE_FMT) : "-";
        Label lblHan = new Label("Phòng " + hd.getMaPhong() + " • Hạn: " + hanChot);
        lblHan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        lblHan.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblHan, Priority.ALWAYS);

        Button btnDetail = new Button("Chi tiết ›");
        btnDetail.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #2563EB; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 6px; -fx-padding: 5 10; -fx-cursor: hand;");
        btnDetail.setOnAction(e -> openChiTietHoaDon(hd.getMaHD()));
        footerRow.getChildren().addAll(lblHan, btnDetail);

        card.getChildren().addAll(topRow, moneyRow, new Separator(), footerRow);
        return card;
    }

    private void loadThanhToanCards() {
        cardsThanhToanContainer.getChildren().clear();
        try {
            List<ThanhToanCuDanDTO> list = service.layLichSuThanhToanCuaToi();
            if (list.isEmpty()) {
                cardsThanhToanContainer.getChildren().add(buildEmptyCard("Chưa có lịch sử thanh toán nào."));
                return;
            }
            for (ThanhToanCuDanDTO tt : list) {
                cardsThanhToanContainer.getChildren().add(buildThanhToanCard(tt));
            }
        } catch (SecurityException | SQLException e) {
            cardsThanhToanContainer.getChildren().add(buildEmptyCard("Lỗi tải lịch sử thanh toán: " + e.getMessage()));
        }
    }

    private VBox buildThanhToanCard(ThanhToanCuDanDTO tt) {
        VBox card = new VBox(6);
        card.getStyleClass().add("mobile-card");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label(String.format("Biên lai #%d • HĐ #%d (Kỳ %02d/%d)",
                tt.getMaThanhToan(), tt.getMaHD(), tt.getThang(), tt.getNam()));
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0F172A;");
        lblTitle.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitle, Priority.ALWAYS);

        Label lblAmount = new Label("+" + service.formatVnd(tt.getSoTien()) + " đ");
        lblAmount.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #15803D;");
        topRow.getChildren().addAll(lblTitle, lblAmount);

        String time = tt.getNgayThanhToan() != null ? tt.getNgayThanhToan().format(DATETIME_FMT) : "-";
        String maGD = (tt.getMaGiaoDich() != null && !tt.getMaGiaoDich().isBlank()) ? tt.getMaGiaoDich() : "Không có";
        Label lblMeta = new Label("Hình thức: " + tt.getHinhThuc() + " • Mã GD: " + maGD);
        lblMeta.setStyle("-fx-text-fill: #334155; -fx-font-size: 12px;");
        lblMeta.setWrapText(true);

        Label lblTime = new Label("Thời gian: " + time + " • Trạng thái: " + tt.getTrangThai());
        lblTime.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        lblTime.setWrapText(true);

        card.getChildren().addAll(topRow, lblMeta, lblTime);
        return card;
    }

    private void openChiTietHoaDon(int maHD) {
        try {
            ChiTietHoaDonDayDuDTO detail = service.layChiTietHoaDonCuaToi(maHD);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ChiTietHoaDonMobileView.fxml"));
            Scene scene = new Scene(loader.load(), 410, 690);

            ChiTietHoaDonMobileController ctrl = loader.getController();
            ctrl.setData(detail);

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mobileViewportContainer.getScene().getWindow());
            dialog.setTitle("Chi tiết hóa đơn #" + maHD);
            dialog.setMinWidth(360);
            dialog.setMinHeight(560);
            dialog.setScene(scene);
            dialog.showAndWait();
        } catch (SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException | IOException e) {
            showError("Không thể mở chi tiết hóa đơn: " + e.getMessage());
        }
    }

    @FXML
    private void handlePortalChangePassword() {
        lblPortalPassMessage.setVisible(false);
        lblPortalPassMessage.setManaged(false);
        try {
            int maTK = UserSession.getInstance().getMaTK();
            authService.changePassword(
                    maTK,
                    txtPortalOldPass.getText(),
                    txtPortalNewPass.getText(),
                    txtPortalConfirmPass.getText()
            );
            txtPortalOldPass.clear();
            txtPortalNewPass.clear();
            txtPortalConfirmPass.clear();
            lblPortalPassMessage.setText("Đổi mật khẩu thành công!");
            lblPortalPassMessage.getStyleClass().setAll("success-banner");
            lblPortalPassMessage.setVisible(true);
            lblPortalPassMessage.setManaged(true);
        } catch (IllegalArgumentException | SecurityException e) {
            lblPortalPassMessage.setText(e.getMessage());
            lblPortalPassMessage.getStyleClass().setAll("error-banner");
            lblPortalPassMessage.setVisible(true);
            lblPortalPassMessage.setManaged(true);
        } catch (SQLException e) {
            lblPortalPassMessage.setText("Lỗi cơ sở dữ liệu: " + e.getMessage());
            lblPortalPassMessage.getStyleClass().setAll("error-banner");
            lblPortalPassMessage.setVisible(true);
            lblPortalPassMessage.setManaged(true);
        }
    }

    private VBox buildEmptyCard(String msg) {
        VBox box = new VBox();
        box.getStyleClass().add("mobile-card");
        box.setAlignment(Pos.CENTER);
        Label lbl = new Label(msg);
        lbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
        lbl.setWrapText(true);
        box.getChildren().add(lbl);
        return box;
    }

    private Label createStatusBadge(String trangThai) {
        Label badge = new Label(trangThai != null ? trangThai : "");
        badge.getStyleClass().add("badge-pill");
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
        return badge;
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Thông báo");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

package vn.bluemoon.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.HoaDonSummary;
import vn.bluemoon.model.ThanhToanRecord;
import vn.bluemoon.service.ThuTienService;
import vn.bluemoon.util.ExportUtil;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller xử lý nghiệp vụ Thu tiền & Xuất biên lai (FT-05).
 */
public class ThanhToanTabController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ThuTienService thuTienService = new ThuTienService();
    private Runnable onDataChanged;

    @FXML private TextField txtSearchInvoice;
    @FXML private ComboBox<String> cbFilterMonth;
    @FXML private ComboBox<String> cbFilterYear;
    @FXML private ComboBox<String> cbFilterStatus;
    @FXML private Label lblInvoiceCount;

    @FXML private TableView<HoaDonSummary> tblInvoices;
    @FXML private TableColumn<HoaDonSummary, Integer> colHdId;
    @FXML private TableColumn<HoaDonSummary, String> colHdPhong;
    @FXML private TableColumn<HoaDonSummary, String> colHdChuHo;
    @FXML private TableColumn<HoaDonSummary, String> colHdKy;
    @FXML private TableColumn<HoaDonSummary, String> colHdTongTien;
    @FXML private TableColumn<HoaDonSummary, String> colHdDaThu;
    @FXML private TableColumn<HoaDonSummary, String> colHdConNo;
    @FXML private TableColumn<HoaDonSummary, String> colHdHanChot;
    @FXML private TableColumn<HoaDonSummary, String> colHdTrangThai;

    @FXML private TableView<ChiTietHoaDonItem> tblDetails;
    @FXML private TableColumn<ChiTietHoaDonItem, String> colCtTen;
    @FXML private TableColumn<ChiTietHoaDonItem, String> colCtSoLuong;
    @FXML private TableColumn<ChiTietHoaDonItem, String> colCtDonGia;
    @FXML private TableColumn<ChiTietHoaDonItem, String> colCtThanhTien;

    @FXML private TableView<ThanhToanRecord> tblPaymentHistory;
    @FXML private TableColumn<ThanhToanRecord, Integer> colTtId;
    @FXML private TableColumn<ThanhToanRecord, String> colTtSoTien;
    @FXML private TableColumn<ThanhToanRecord, String> colTtHinhThuc;
    @FXML private TableColumn<ThanhToanRecord, String> colTtMaGd;
    @FXML private TableColumn<ThanhToanRecord, String> colTtNgay;

    @FXML private Label lblSelectedInvoice;
    @FXML private TextField txtSoTienThu;
    @FXML private ComboBox<String> cbHinhThuc;
    @FXML private TextField txtMaGiaoDich;
    @FXML private Button btnConfirmPayment;
    @FXML private Button btnExportReceipt;

    private final ObservableList<HoaDonSummary> invoiceList = FXCollections.observableArrayList();
    private final ObservableList<ChiTietHoaDonItem> detailList = FXCollections.observableArrayList();
    private final ObservableList<ThanhToanRecord> paymentHistoryList = FXCollections.observableArrayList();

    public void setOnDataChanged(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
    }

    @FXML
    public void initialize() {
        setupFilters();
        setupInvoiceTable();
        setupDetailAndPaymentTables();

        tblInvoices.setItems(invoiceList);
        tblDetails.setItems(detailList);
        tblPaymentHistory.setItems(paymentHistoryList);

        tblInvoices.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            onInvoiceSelected(newVal);
        });

        cbHinhThuc.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isCash = "Tiền mặt".equals(newVal);
            txtMaGiaoDich.setDisable(isCash);
            if (isCash) {
                txtMaGiaoDich.clear();
            }
        });

        loadInvoices();
    }

    private void setupFilters() {
        cbFilterMonth.getItems().add("Tất cả");
        for (int m = 1; m <= 12; m++) {
            cbFilterMonth.getItems().add(String.valueOf(m));
        }
        cbFilterMonth.setValue("Tất cả");

        int currentYear = LocalDate.now().getYear();
        cbFilterYear.getItems().add("Tất cả");
        for (int y = currentYear + 1; y >= 2024; y--) {
            cbFilterYear.getItems().add(String.valueOf(y));
        }
        cbFilterYear.setValue("Tất cả");

        cbFilterStatus.getItems().addAll(
                "Tất cả", "Chưa thanh toán", "Thanh toán một phần", "Quá hạn", "Đã thanh toán", "Đã hủy"
        );
        cbFilterStatus.setValue("Tất cả");

        cbHinhThuc.getItems().addAll("Tiền mặt", "Chuyển khoản");
        cbHinhThuc.setValue("Tiền mặt");
        txtMaGiaoDich.setDisable(true);
    }

    private void setupInvoiceTable() {
        colHdId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMaHD()));
        colHdPhong.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaPhong()));
        colHdChuHo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenChuHo()));
        colHdKy.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKyHoaDon()));
        colHdTongTien.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getTongTien())));
        colHdDaThu.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getDaThanhToan())));
        colHdConNo.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getConNo())));
        colHdHanChot.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getHanChot();
            return new SimpleStringProperty(d != null ? d.format(DATE_FMT) : "");
        });
        colHdTrangThai.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTrangThai()));
    }

    private void setupDetailAndPaymentTables() {
        colCtTen.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenKhoanThu()));
        colCtSoLuong.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSoLuong() + " " + c.getValue().getDonViTinh()));
        colCtDonGia.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getDonGiaApDung())));
        colCtThanhTien.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getThanhTien())));

        colTtId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMaThanhToan()));
        colTtSoTien.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getSoTien())));
        colTtHinhThuc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHinhThuc()));
        colTtMaGd.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMaGiaoDich() != null ? c.getValue().getMaGiaoDich() : "-"));
        colTtNgay.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNgayThanhToan() != null ? c.getValue().getNgayThanhToan().format(DATETIME_FMT) : ""));
    }

    @FXML
    private void handleSearchInvoices() {
        loadInvoices();
    }

    @FXML
    private void handleSyncOverdue() {
        try {
            int updated = thuTienService.syncOverdueStatus();
            showAlert(Alert.AlertType.INFORMATION, "Cập nhật quá hạn",
                    "Đã chuyển " + updated + " hóa đơn trễ hạn sang trạng thái 'Quá hạn'.");
            loadInvoices();
            notifyDataChanged();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleConfirmPayment() {
        HoaDonSummary selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn hóa đơn", "Vui lòng chọn một hóa đơn để thu tiền.");
            return;
        }

        BigDecimal soTien;
        try {
            String raw = txtSoTienThu.getText().replace(",", "").replace(".", "").trim();
            soTien = new BigDecimal(raw);
        } catch (Exception e) {
            showAlert(Alert.AlertType.WARNING, "Số tiền không hợp lệ", "Vui lòng nhập số tiền hợp lệ.");
            return;
        }

        String hinhThuc = cbHinhThuc.getValue();
        String maGd = txtMaGiaoDich.getText();

        try {
            ThanhToanRecord rec = thuTienService.confirmPayment(selected.getMaHD(), soTien, hinhThuc, maGd);
            showAlert(Alert.AlertType.INFORMATION, "Thu tiền thành công",
                    "Đã ghi nhận giao dịch #" + rec.getMaThanhToan() + " với số tiền "
                            + ExportUtil.formatCurrency(soTien) + ".");
            int maHD = selected.getMaHD();
            loadInvoices();
            notifyDataChanged();
            reselectInvoice(maHD);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Không thể xác nhận", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleExportReceipt() {
        HoaDonSummary selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn hóa đơn", "Vui lòng chọn hóa đơn cần xuất biên lai.");
            return;
        }
        if (selected.getDaThanhToan() == null || selected.getDaThanhToan().compareTo(BigDecimal.ZERO) <= 0) {
            showAlert(Alert.AlertType.WARNING, "Chưa có thanh toán", "Hóa đơn này chưa có giao dịch thu tiền nào.");
            return;
        }

        ThanhToanRecord selectedPayment = tblPaymentHistory.getSelectionModel().getSelectedItem();
        if (selectedPayment == null && !paymentHistoryList.isEmpty()) {
            selectedPayment = paymentHistoryList.get(0);
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Lưu biên lai thu tiền");
        chooser.setInitialFileName("BienLai_" + selected.getMaPhong() + "_HD" + selected.getMaHD() + ".html");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("HTML (In / Lưu PDF)", "*.html"));
        File outFile = chooser.showSaveDialog(tblInvoices.getScene().getWindow());
        if (outFile == null) {
            return;
        }

        try {
            ExportUtil.exportReceiptHtml(selected, detailList, selectedPayment, outFile);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(outFile.toURI());
            }
            showAlert(Alert.AlertType.INFORMATION, "Xuất biên lai thành công",
                    "Đã lưu biên lai tại:\n" + outFile.getAbsolutePath());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xuất biên lai", e.getMessage());
        }
    }

    public void loadInvoices() {
        Integer thang = "Tất cả".equals(cbFilterMonth.getValue()) ? null : Integer.parseInt(cbFilterMonth.getValue());
        Integer nam = "Tất cả".equals(cbFilterYear.getValue()) ? null : Integer.parseInt(cbFilterYear.getValue());
        String status = cbFilterStatus.getValue();
        String keyword = txtSearchInvoice.getText();

        try {
            List<HoaDonSummary> list = thuTienService.getInvoices(thang, nam, status, keyword);
            invoiceList.setAll(list);
            lblInvoiceCount.setText(list.size() + " hóa đơn");
        } catch (Exception e) {
            lblInvoiceCount.setText("Lỗi kết nối DB");
            showAlert(Alert.AlertType.ERROR, "Không thể tải danh sách hóa đơn", e.getMessage());
        }
    }

    private void onInvoiceSelected(HoaDonSummary hd) {
        detailList.clear();
        paymentHistoryList.clear();
        if (hd == null) {
            lblSelectedInvoice.setText("Chưa chọn hóa đơn");
            txtSoTienThu.clear();
            btnConfirmPayment.setDisable(true);
            btnExportReceipt.setDisable(true);
            return;
        }

        lblSelectedInvoice.setText(String.format("HĐ #%d - Phòng %s (%s)",
                hd.getMaHD(), hd.getMaPhong(), hd.getKyHoaDon()));

        boolean canPay = hd.getConNo() != null
                && hd.getConNo().compareTo(BigDecimal.ZERO) > 0
                && !"Đã hủy".equals(hd.getTrangThai());
        btnConfirmPayment.setDisable(!canPay);
        txtSoTienThu.setText(canPay ? hd.getConNo().toBigInteger().toString() : "0");
        btnExportReceipt.setDisable(hd.getDaThanhToan() == null || hd.getDaThanhToan().compareTo(BigDecimal.ZERO) <= 0);

        try {
            detailList.setAll(thuTienService.getInvoiceDetails(hd.getMaHD()));
            paymentHistoryList.setAll(thuTienService.getPaymentHistory(hd.getMaHD()));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi tải chi tiết hóa đơn", e.getMessage());
        }
    }

    private void reselectInvoice(int maHD) {
        for (HoaDonSummary hd : invoiceList) {
            if (hd.getMaHD() == maHD) {
                tblInvoices.getSelectionModel().select(hd);
                return;
            }
        }
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

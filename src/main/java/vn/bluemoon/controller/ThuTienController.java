package vn.bluemoon.controller;


import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.DoanhThuThang;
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

public class ThuTienController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ThuTienService thuTienService = new ThuTienService();

    // --- Tab 1: Thu tiền & Biên lai ---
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

    // --- Tab 2: Báo cáo doanh thu & Nợ quá hạn ---
    @FXML private ComboBox<Integer> cbReportYear;
    @FXML private TextField txtReportSearch;
    @FXML private CheckBox chkOnlyOverdue;

    @FXML private Label lblKpiTotalRevenue;
    @FXML private Label lblKpiCash;
    @FXML private Label lblKpiTransfer;
    @FXML private Label lblKpiTotalDebt;
    @FXML private Label lblOverdueCount;

    @FXML private BarChart<String, Number> chartRevenue;
    @FXML private TableView<DoanhThuThang> tblMonthlyRevenue;
    @FXML private TableColumn<DoanhThuThang, String> colRevThang;
    @FXML private TableColumn<DoanhThuThang, String> colRevTienMat;
    @FXML private TableColumn<DoanhThuThang, String> colRevChuyenKhoan;
    @FXML private TableColumn<DoanhThuThang, String> colRevTong;

    @FXML private TableView<HoaDonSummary> tblOverdue;
    @FXML private TableColumn<HoaDonSummary, String> colNoPhong;
    @FXML private TableColumn<HoaDonSummary, String> colNoChuHo;
    @FXML private TableColumn<HoaDonSummary, String> colNoSdt;
    @FXML private TableColumn<HoaDonSummary, String> colNoKy;
    @FXML private TableColumn<HoaDonSummary, String> colNoConNo;
    @FXML private TableColumn<HoaDonSummary, String> colNoHanChot;
    @FXML private TableColumn<HoaDonSummary, String> colNoQuaHan;
    @FXML private TableColumn<HoaDonSummary, String> colNoTrangThai;

    private final ObservableList<HoaDonSummary> invoiceList = FXCollections.observableArrayList();
    private final ObservableList<ChiTietHoaDonItem> detailList = FXCollections.observableArrayList();
    private final ObservableList<ThanhToanRecord> paymentHistoryList = FXCollections.observableArrayList();
    private final ObservableList<DoanhThuThang> monthlyRevenueList = FXCollections.observableArrayList();
    private final ObservableList<HoaDonSummary> overdueList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupFilters();
        setupInvoiceTable();
        setupDetailAndPaymentTables();
        setupReportTables();

        tblInvoices.setItems(invoiceList);
        tblDetails.setItems(detailList);
        tblPaymentHistory.setItems(paymentHistoryList);
        tblMonthlyRevenue.setItems(monthlyRevenueList);
        tblOverdue.setItems(overdueList);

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
        loadReports();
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
            cbReportYear.getItems().add(y);
        }
        cbFilterYear.setValue("Tất cả");
        cbReportYear.setValue(currentYear);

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

    private void setupReportTables() {
        colRevThang.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getThangLabel()));
        colRevTienMat.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getTienMat())));
        colRevChuyenKhoan.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getChuyenKhoan())));
        colRevTong.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getTongDoanhThu())));

        colNoPhong.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaPhong()));
        colNoChuHo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenChuHo()));
        colNoSdt.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSoDienThoai()));
        colNoKy.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKyHoaDon()));
        colNoConNo.setCellValueFactory(c -> new SimpleStringProperty(ExportUtil.formatCurrency(c.getValue().getConNo())));
        colNoHanChot.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getHanChot() != null ? c.getValue().getHanChot().format(DATE_FMT) : ""));
        colNoQuaHan.setCellValueFactory(c -> {
            long days = c.getValue().getSoNgayQuaHan();
            return new SimpleStringProperty(days > 0 ? days + " ngày" : "-");
        });
        colNoTrangThai.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTrangThai()));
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
            loadReports();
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
            loadReports();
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

    @FXML
    private void handleLoadReports() {
        loadReports();
    }

    @FXML
    private void handleExportRevenueCsv() {
        Integer year = cbReportYear.getValue();
        if (year == null) {
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Xuất báo cáo doanh thu");
        chooser.setInitialFileName("BaoCaoDoanhThu_" + year + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File", "*.csv"));
        File outFile = chooser.showSaveDialog(tblMonthlyRevenue.getScene().getWindow());
        if (outFile == null) {
            return;
        }
        try {
            ExportUtil.exportRevenueCsv(year, monthlyRevenueList, outFile);
            showAlert(Alert.AlertType.INFORMATION, "Xuất báo cáo thành công",
                    "Đã lưu tại:\n" + outFile.getAbsolutePath());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xuất file", e.getMessage());
        }
    }

    @FXML
    private void handleExportOverdueCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Xuất danh sách nợ quá hạn");
        chooser.setInitialFileName("DanhSachNoQuaHan.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File", "*.csv"));
        File outFile = chooser.showSaveDialog(tblOverdue.getScene().getWindow());
        if (outFile == null) {
            return;
        }
        try {
            ExportUtil.exportOverdueCsv(overdueList, outFile);
            showAlert(Alert.AlertType.INFORMATION, "Xuất danh sách thành công",
                    "Đã lưu tại:\n" + outFile.getAbsolutePath());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xuất file", e.getMessage());
        }
    }

    private void loadInvoices() {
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

    private void loadReports() {
        Integer year = cbReportYear.getValue();
        if (year == null) {
            return;
        }
        try {
            List<DoanhThuThang> revList = thuTienService.getRevenueByMonth(year);
            monthlyRevenueList.setAll(revList);

            BigDecimal totalCash = BigDecimal.ZERO;
            BigDecimal totalTransfer = BigDecimal.ZERO;
            XYChart.Series<String, Number> cashSeries = new XYChart.Series<>();
            cashSeries.setName("Tiền mặt");
            XYChart.Series<String, Number> transferSeries = new XYChart.Series<>();
            transferSeries.setName("Chuyển khoản");

            for (DoanhThuThang dt : revList) {
                totalCash = totalCash.add(dt.getTienMat());
                totalTransfer = totalTransfer.add(dt.getChuyenKhoan());
                String label = "T" + dt.getThang();
                cashSeries.getData().add(new XYChart.Data<>(label, dt.getTienMat()));
                transferSeries.getData().add(new XYChart.Data<>(label, dt.getChuyenKhoan()));
            }

            chartRevenue.getData().clear();
            chartRevenue.getData().addAll(cashSeries, transferSeries);

            lblKpiCash.setText(ExportUtil.formatCurrency(totalCash));
            lblKpiTransfer.setText(ExportUtil.formatCurrency(totalTransfer));
            lblKpiTotalRevenue.setText(ExportUtil.formatCurrency(totalCash.add(totalTransfer)));

            List<HoaDonSummary> debtList = thuTienService.getUnpaidOrOverdueInvoices(
                    null, chkOnlyOverdue.isSelected(), txtReportSearch.getText());
            overdueList.setAll(debtList);
            lblOverdueCount.setText(debtList.size() + " hóa đơn");

            BigDecimal totalDebt = BigDecimal.ZERO;
            for (HoaDonSummary hd : debtList) {
                if (hd.getConNo() != null) {
                    totalDebt = totalDebt.add(hd.getConNo());
                }
            }
            lblKpiTotalDebt.setText(ExportUtil.formatCurrency(totalDebt));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi tải báo cáo", e.getMessage());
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

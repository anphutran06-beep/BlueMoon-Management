package vn.bluemoon.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import vn.bluemoon.model.DoanhThuThang;
import vn.bluemoon.model.HoaDonSummary;
import vn.bluemoon.service.ThuTienService;
import vn.bluemoon.util.ExportUtil;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller xử lý Báo cáo doanh thu & Danh sách nợ quá hạn (FT-08).
 */
public class BaoCaoTabController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ThuTienService thuTienService = new ThuTienService();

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

    private final ObservableList<DoanhThuThang> monthlyRevenueList = FXCollections.observableArrayList();
    private final ObservableList<HoaDonSummary> overdueList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear + 1; y >= 2024; y--) {
            cbReportYear.getItems().add(y);
        }
        cbReportYear.setValue(currentYear);

        setupReportTables();
        tblMonthlyRevenue.setItems(monthlyRevenueList);
        tblOverdue.setItems(overdueList);

        loadReports();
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

    public void loadReports() {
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

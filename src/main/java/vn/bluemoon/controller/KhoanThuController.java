package vn.bluemoon.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import vn.bluemoon.model.ChiSoDienNuocDTO;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.KetQuaSinhHoaDonDTO;
import vn.bluemoon.model.KhoanThuHienHanhDTO;
import vn.bluemoon.model.LichSuDonGia;
import vn.bluemoon.service.ChiSoDienNuocService;
import vn.bluemoon.service.KhoanThuService;
import vn.bluemoon.service.SinhHoaDonService;
import vn.bluemoon.util.ExportUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Điều khiển màn hình Khoản thu & Chỉ số điện nước (FT-02 & FT-04).
 */
public class KhoanThuController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final List<String> LOAI_PHI_OPTIONS = List.of(
            KhoanThuService.LOAI_CHI_SO,
            KhoanThuService.LOAI_DIEN_TICH,
            KhoanThuService.LOAI_CO_DINH,
            KhoanThuService.LOAI_TU_NGUYEN
    );

    private final KhoanThuService khoanThuService = new KhoanThuService();
    private final ChiSoDienNuocService chiSoService = new ChiSoDienNuocService();
    private final SinhHoaDonService sinhHoaDonService = new SinhHoaDonService();

    // ==================== TAB PANES ====================
    @FXML private TabPane mainTabPane;
    @FXML private Tab tabKhoanThu;
    @FXML private Tab tabChiSoHoaDon;

    // ==================== TAB 1: FT-02 KHOẢN THU & BẢNG GIÁ ====================
    @FXML private TextField txtSearchKhoanThu;
    @FXML private ComboBox<String> cbFilterLoaiPhi;
    @FXML private ComboBox<String> cbFilterTrangThaiFee;
    @FXML private Label lblKhoanThuCount;

    @FXML private TableView<KhoanThuHienHanhDTO> tblKhoanThu;
    @FXML private TableColumn<KhoanThuHienHanhDTO, Integer> colKtMa;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtTen;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtDvt;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtLoaiPhi;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtBatBuoc;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtDonGia;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtNgayApDung;
    @FXML private TableColumn<KhoanThuHienHanhDTO, String> colKtTrangThai;

    @FXML private Label lblFormModeTitle;
    @FXML private TextField txtTenKhoanThu;
    @FXML private TextField txtDonViTinh;
    @FXML private ComboBox<String> cbLoaiPhi;
    @FXML private CheckBox chkBatBuoc;
    @FXML private CheckBox chkTrangThaiFee;
    @FXML private GridPane boxGiaBanDau;
    @FXML private TextField txtDonGiaBanDau;
    @FXML private DatePicker dpNgayApDungBanDau;
    @FXML private Button btnSaveKhoanThu;
    @FXML private Button btnToggleTrangThaiFee;
    @FXML private Button btnDeleteKhoanThu;

    @FXML private Label lblPriceHistoryTarget;
    @FXML private TextField txtDonGiaMoi;
    @FXML private DatePicker dpNgayApDungMoi;
    @FXML private Button btnCapNhatGiaMoi;

    @FXML private TableView<LichSuDonGia> tblLichSuGia;
    @FXML private TableColumn<LichSuDonGia, String> colLsDonGia;
    @FXML private TableColumn<LichSuDonGia, String> colLsNgayApDung;
    @FXML private TableColumn<LichSuDonGia, String> colLsNgayKetThuc;

    // ==================== TAB 2: FT-04 CHỈ SỐ ĐIỆN NƯỚC & SINH HÓA ĐƠN ====================
    @FXML private ComboBox<Integer> cbKyThang;
    @FXML private ComboBox<Integer> cbKyNam;
    @FXML private DatePicker dpHanChot;
    @FXML private Button btnSinhHoaDonHangLoat;
    @FXML private Label lblBangChotSummary;

    @FXML private TableView<ChiSoDienNuocDTO> tblChiSoDienNuoc;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsPhong;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsChuHo;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsDienTich;
    @FXML private TableColumn<ChiSoDienNuocDTO, Integer> colCsDienCu;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsDienMoi;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsDienTieuThu;
    @FXML private TableColumn<ChiSoDienNuocDTO, Integer> colCsNuocCu;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsNuocMoi;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsNuocTieuThu;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsNgayChot;
    @FXML private TableColumn<ChiSoDienNuocDTO, String> colCsTrangThaiHd;

    @FXML private Label lblSelectedRoomInfo;
    @FXML private ComboBox<String> cbPhongChiSo;
    @FXML private DatePicker dpNgayChotChiSo;
    @FXML private TextField txtDienCu;
    @FXML private TextField txtDienMoi;
    @FXML private Label lblDienTieuThu;
    @FXML private TextField txtNuocCu;
    @FXML private TextField txtNuocMoi;
    @FXML private Label lblNuocTieuThu;
    @FXML private Label lblChiSoWarning;
    @FXML private Button btnNapKyTruoc;
    @FXML private Button btnLuuChiSo;
    @FXML private Button btnLuuVaSinhHoaDon;

    @FXML private VBox boxTuNguyenList;

    private final ObservableList<KhoanThuHienHanhDTO> khoanThuList = FXCollections.observableArrayList();
    private final ObservableList<LichSuDonGia> lichSuGiaList = FXCollections.observableArrayList();
    private final ObservableList<ChiSoDienNuocDTO> bangChotList = FXCollections.observableArrayList();
    private final List<VoluntaryFeeRow> voluntaryFeeRows = new ArrayList<>();

    private KhoanThuHienHanhDTO selectedKhoanThu;
    private boolean isSyncingRoomSelection = false;

    private static class VoluntaryFeeRow {
        final int maKhoanThu;
        final String tenKhoanThu;
        final CheckBox checkBox;
        final TextField amountField;

        VoluntaryFeeRow(int maKhoanThu, String tenKhoanThu, CheckBox checkBox, TextField amountField) {
            this.maKhoanThu = maKhoanThu;
            this.tenKhoanThu = tenKhoanThu;
            this.checkBox = checkBox;
            this.amountField = amountField;
        }
    }

    @FXML
    public void initialize() {
        setupTab1Controls();
        setupTab1Tables();
        setupTab2Controls();
        setupTab2Table();

        loadKhoanThuList(null);
        enterAddKhoanThuMode();

        loadBangChotKyHienTai(null);
        loadVoluntaryFeesSection();

        if (mainTabPane != null) {
            mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (newTab == tabChiSoHoaDon) {
                    loadVoluntaryFeesSection();
                    loadBangChotKyHienTai(cbPhongChiSo.getValue());
                }
            });
        }
    }

    // ==================== THIẾT LẬP TAB 1 (FT-02) ====================

    private void setupTab1Controls() {
        ObservableList<String> filterLoai = FXCollections.observableArrayList("Tất cả");
        filterLoai.addAll(LOAI_PHI_OPTIONS);
        cbFilterLoaiPhi.setItems(filterLoai);
        cbFilterLoaiPhi.setValue("Tất cả");

        cbFilterTrangThaiFee.setItems(FXCollections.observableArrayList("Tất cả", "Đang áp dụng", "Ngừng áp dụng"));
        cbFilterTrangThaiFee.setValue("Tất cả");

        cbLoaiPhi.setItems(FXCollections.observableArrayList(LOAI_PHI_OPTIONS));
        cbLoaiPhi.setValue(KhoanThuService.LOAI_CO_DINH);
        cbLoaiPhi.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isVoluntary = KhoanThuService.LOAI_TU_NGUYEN.equals(newVal);
            if (isVoluntary) {
                chkBatBuoc.setSelected(false);
                chkBatBuoc.setDisable(true);
            } else {
                chkBatBuoc.setDisable(false);
            }
        });

        dpNgayApDungBanDau.setValue(LocalDate.now());
        dpNgayApDungMoi.setValue(LocalDate.now());
    }

    private void setupTab1Tables() {
        colKtMa.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMaKhoanThu()));
        colKtTen.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenKhoanThu()));
        colKtDvt.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDonViTinh()));
        colKtLoaiPhi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLoaiPhi()));
        colKtBatBuoc.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isBatBuoc() ? "Bắt buộc" : "Tự nguyện"));
        colKtDonGia.setCellValueFactory(c -> {
            BigDecimal gia = c.getValue().getDonGiaHienTai();
            return new SimpleStringProperty(gia != null ? ExportUtil.formatCurrency(gia) : "Chưa có giá");
        });
        colKtNgayApDung.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getNgayApDungHienTai();
            return new SimpleStringProperty(d != null ? d.format(DATE_FMT) : "-");
        });
        colKtTrangThai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isTrangThai() ? "Đang áp dụng" : "Ngừng áp dụng"));
        colKtTrangThai.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("Đang áp dụng".equals(item)) {
                    setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #64748B; -fx-font-weight: bold;");
                }
            }
        });

        tblKhoanThu.setItems(khoanThuList);
        tblKhoanThu.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            onKhoanThuSelected(newVal);
        });

        colLsDonGia.setCellValueFactory(c -> new SimpleStringProperty(
                ExportUtil.formatCurrency(c.getValue().getDonGia())));
        colLsNgayApDung.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getNgayApDung();
            return new SimpleStringProperty(d != null ? d.format(DATE_FMT) : "-");
        });
        colLsNgayKetThuc.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getNgayKetThuc();
            return new SimpleStringProperty(d != null ? d.format(DATE_FMT) : "Đang hiệu lực");
        });
        colLsNgayKetThuc.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("Đang hiệu lực".equals(item)) {
                    setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #64748B;");
                }
            }
        });

        tblLichSuGia.setItems(lichSuGiaList);
    }

    private void loadKhoanThuList(Integer reselectMaKhoanThu) {
        String keyword = txtSearchKhoanThu.getText();
        String loaiPhi = cbFilterLoaiPhi.getValue();
        String statusFilter = cbFilterTrangThaiFee.getValue();
        Boolean trangThai = null;
        if ("Đang áp dụng".equals(statusFilter)) {
            trangThai = Boolean.TRUE;
        } else if ("Ngừng áp dụng".equals(statusFilter)) {
            trangThai = Boolean.FALSE;
        }

        try {
            List<KhoanThuHienHanhDTO> list = khoanThuService.layDanhSachKhoanThu(keyword, loaiPhi, trangThai);
            khoanThuList.setAll(list);
            lblKhoanThuCount.setText(list.size() + " khoản thu");

            if (reselectMaKhoanThu != null) {
                for (KhoanThuHienHanhDTO item : khoanThuList) {
                    if (item.getMaKhoanThu() == reselectMaKhoanThu) {
                        tblKhoanThu.getSelectionModel().select(item);
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu",
                    "Không thể tải danh sách khoản thu: " + e.getMessage());
        }
    }

    private void onKhoanThuSelected(KhoanThuHienHanhDTO item) {
        selectedKhoanThu = item;
        if (item == null) {
            enterAddKhoanThuMode();
            return;
        }

        lblFormModeTitle.setText("Cập nhật khoản thu #" + item.getMaKhoanThu());
        txtTenKhoanThu.setText(item.getTenKhoanThu());
        txtDonViTinh.setText(item.getDonViTinh());
        cbLoaiPhi.setValue(item.getLoaiPhi());

        boolean isVoluntary = KhoanThuService.LOAI_TU_NGUYEN.equals(item.getLoaiPhi());
        chkBatBuoc.setSelected(!isVoluntary && item.isBatBuoc());
        chkBatBuoc.setDisable(isVoluntary);
        chkTrangThaiFee.setSelected(item.isTrangThai());
        chkTrangThaiFee.setDisable(false);

        setInitialPriceVisible(false);
        btnSaveKhoanThu.setText("Lưu cập nhật");
        btnToggleTrangThaiFee.setDisable(false);
        btnToggleTrangThaiFee.setText(item.isTrangThai() ? "Ngừng áp dụng" : "Kích hoạt lại");
        btnDeleteKhoanThu.setDisable(false);

        lblPriceHistoryTarget.setText(item.getTenKhoanThu());
        txtDonGiaMoi.setText(item.getDonGiaHienTai() != null
                ? item.getDonGiaHienTai().stripTrailingZeros().toPlainString()
                : "");
        LocalDate suggestedDate = LocalDate.now();
        if (item.getNgayApDungHienTai() != null && !suggestedDate.isAfter(item.getNgayApDungHienTai())) {
            suggestedDate = item.getNgayApDungHienTai().plusDays(1);
        }
        dpNgayApDungMoi.setValue(suggestedDate);
        btnCapNhatGiaMoi.setDisable(false);

        loadPriceHistory(item.getMaKhoanThu());
    }

    private void enterAddKhoanThuMode() {
        selectedKhoanThu = null;
        lblFormModeTitle.setText("Thêm khoản thu mới");
        txtTenKhoanThu.clear();
        txtDonViTinh.clear();
        cbLoaiPhi.setValue(KhoanThuService.LOAI_CO_DINH);
        chkBatBuoc.setDisable(false);
        chkBatBuoc.setSelected(true);
        chkTrangThaiFee.setSelected(true);
        chkTrangThaiFee.setDisable(true);

        setInitialPriceVisible(true);
        txtDonGiaBanDau.clear();
        dpNgayApDungBanDau.setValue(LocalDate.now());

        btnSaveKhoanThu.setText("Thêm khoản thu");
        btnToggleTrangThaiFee.setDisable(true);
        btnDeleteKhoanThu.setDisable(true);

        lblPriceHistoryTarget.setText("Chưa chọn khoản thu");
        txtDonGiaMoi.clear();
        dpNgayApDungMoi.setValue(LocalDate.now());
        btnCapNhatGiaMoi.setDisable(true);
        lichSuGiaList.clear();
    }

    private void setInitialPriceVisible(boolean visible) {
        boxGiaBanDau.setVisible(visible);
        boxGiaBanDau.setManaged(visible);
    }

    private void loadPriceHistory(int maKhoanThu) {
        try {
            List<LichSuDonGia> history = khoanThuService.layLichSuDonGia(maKhoanThu);
            lichSuGiaList.setAll(history);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi tải lịch sử giá", e.getMessage());
        }
    }

    @FXML
    private void handleSearchKhoanThu() {
        loadKhoanThuList(selectedKhoanThu != null ? selectedKhoanThu.getMaKhoanThu() : null);
    }

    @FXML
    private void handleResetKhoanThuForm() {
        txtSearchKhoanThu.clear();
        cbFilterLoaiPhi.setValue("Tất cả");
        cbFilterTrangThaiFee.setValue("Tất cả");
        tblKhoanThu.getSelectionModel().clearSelection();
        enterAddKhoanThuMode();
        loadKhoanThuList(null);
    }

    @FXML
    private void handleOpenAddKhoanThuMode() {
        tblKhoanThu.getSelectionModel().clearSelection();
        enterAddKhoanThuMode();
        txtTenKhoanThu.requestFocus();
    }

    @FXML
    private void handleSaveKhoanThu() {
        String ten = txtTenKhoanThu.getText();
        String dvt = txtDonViTinh.getText();
        String loaiPhi = cbLoaiPhi.getValue();
        boolean batBuoc = chkBatBuoc.isSelected();

        try {
            if (selectedKhoanThu == null) {
                BigDecimal donGiaBanDau = parseMoneyInput(txtDonGiaBanDau.getText(), "Đơn giá ban đầu");
                LocalDate ngayApDung = dpNgayApDungBanDau.getValue();
                if (ngayApDung == null) {
                    showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn ngày áp dụng đơn giá đầu.");
                    return;
                }

                int newId = khoanThuService.themKhoanThu(ten, dvt, loaiPhi, batBuoc, donGiaBanDau, ngayApDung);
                loadKhoanThuList(newId);
                loadVoluntaryFeesSection();
                showAlert(Alert.AlertType.INFORMATION, "Thành công",
                        "Đã thêm khoản thu '" + ten.trim() + "' với đơn giá " + ExportUtil.formatCurrency(donGiaBanDau) + ".");
            } else {
                int maKt = selectedKhoanThu.getMaKhoanThu();
                khoanThuService.capNhatKhoanThu(maKt, ten, dvt, loaiPhi, batBuoc, chkTrangThaiFee.isSelected());
                loadKhoanThuList(maKt);
                loadVoluntaryFeesSection();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật thông tin khoản thu #" + maKt + ".");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleToggleTrangThaiKhoanThu() {
        if (selectedKhoanThu == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn khoản thu", "Vui lòng chọn khoản thu trên bảng.");
            return;
        }
        int maKt = selectedKhoanThu.getMaKhoanThu();
        boolean newStatus = !selectedKhoanThu.isTrangThai();
        try {
            khoanThuService.doiTrangThaiKhoanThu(maKt, newStatus);
            loadKhoanThuList(maKt);
            loadVoluntaryFeesSection();
            showAlert(Alert.AlertType.INFORMATION, "Thành công",
                    newStatus ? "Đã kích hoạt lại khoản thu." : "Đã chuyển khoản thu sang trạng thái ngừng áp dụng.");
        } catch (IllegalArgumentException | SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật trạng thái", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteKhoanThu() {
        if (selectedKhoanThu == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn khoản thu", "Vui lòng chọn khoản thu cần xóa.");
            return;
        }

        int maKt = selectedKhoanThu.getMaKhoanThu();
        String ten = selectedKhoanThu.getTenKhoanThu();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa khoản thu '" + ten + "' không?\n"
                        + "(Nếu khoản thu đã phát sinh trong hóa đơn, hệ thống sẽ tự động chuyển sang Ngừng áp dụng.)",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Xác nhận xóa khoản thu");
        confirm.setHeaderText(null);

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.YES) {
            return;
        }

        try {
            boolean hardDeleted = khoanThuService.xoaHoacVoHieuHoaKhoanThu(maKt);
            if (hardDeleted) {
                enterAddKhoanThuMode();
                loadKhoanThuList(null);
                showAlert(Alert.AlertType.INFORMATION, "Đã xóa", "Đã xóa hoàn toàn khoản thu '" + ten + "'.");
            } else {
                loadKhoanThuList(maKt);
                showAlert(Alert.AlertType.INFORMATION, "Đã vô hiệu hóa mềm",
                        "Khoản thu '" + ten + "' đã từng xuất hiện trên hóa đơn nên đã chuyển sang Ngừng áp dụng.");
            }
            loadVoluntaryFeesSection();
        } catch (IllegalArgumentException | SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xóa khoản thu", e.getMessage());
        }
    }

    @FXML
    private void handleCapNhatDonGiaMoi() {
        if (selectedKhoanThu == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn khoản thu", "Vui lòng chọn khoản thu cần đổi đơn giá.");
            return;
        }
        try {
            BigDecimal donGiaMoi = parseMoneyInput(txtDonGiaMoi.getText(), "Đơn giá mới");
            LocalDate ngayApDungMoi = dpNgayApDungMoi.getValue();
            if (ngayApDungMoi == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn ngày áp dụng đơn giá mới.");
                return;
            }

            int maKt = selectedKhoanThu.getMaKhoanThu();
            khoanThuService.doiDonGiaMoi(maKt, donGiaMoi, ngayApDungMoi);
            loadKhoanThuList(maKt);
            loadPriceHistory(maKt);
            loadVoluntaryFeesSection();
            showAlert(Alert.AlertType.INFORMATION, "Cập nhật giá thành công",
                    "Đã áp dụng đơn giá mới " + ExportUtil.formatCurrency(donGiaMoi)
                            + " từ ngày " + ngayApDungMoi.format(DATE_FMT)
                            + ".\nCác hóa đơn cũ vẫn giữ nguyên đơn giá tại thời điểm lập.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Không thể đổi đơn giá", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    // ==================== THIẾT LẬP TAB 2 (FT-04) ====================

    private void setupTab2Controls() {
        LocalDate now = LocalDate.now();
        List<Integer> months = new ArrayList<>(12);
        for (int m = 1; m <= 12; m++) {
            months.add(m);
        }
        cbKyThang.setItems(FXCollections.observableArrayList(months));
        cbKyThang.setValue(now.getMonthValue());

        List<Integer> years = new ArrayList<>();
        for (int y = now.getYear() + 1; y >= 2024; y--) {
            years.add(y);
        }
        cbKyNam.setItems(FXCollections.observableArrayList(years));
        cbKyNam.setValue(now.getYear());

        updateDefaultHanChot();
        dpNgayChotChiSo.setValue(now);

        cbKyThang.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && cbKyNam.getValue() != null) {
                updateDefaultHanChot();
                loadBangChotKyHienTai(cbPhongChiSo.getValue());
            }
        });
        cbKyNam.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && cbKyThang.getValue() != null) {
                updateDefaultHanChot();
                loadBangChotKyHienTai(cbPhongChiSo.getValue());
            }
        });

        cbPhongChiSo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!isSyncingRoomSelection && newVal != null) {
                onRoomComboChanged(newVal);
            }
        });

        txtDienCu.textProperty().addListener((obs, o, n) -> updateConsumptionPreview());
        txtDienMoi.textProperty().addListener((obs, o, n) -> updateConsumptionPreview());
        txtNuocCu.textProperty().addListener((obs, o, n) -> updateConsumptionPreview());
        txtNuocMoi.textProperty().addListener((obs, o, n) -> updateConsumptionPreview());
    }

    private void setupTab2Table() {
        colCsPhong.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaPhong()));
        colCsChuHo.setCellValueFactory(c -> {
            String ten = c.getValue().getTenChuHo();
            return new SimpleStringProperty(ten != null && !ten.isBlank() ? ten : "(Chưa có chủ hộ)");
        });
        colCsDienTich.setCellValueFactory(c -> {
            BigDecimal dt = c.getValue().getDienTich();
            return new SimpleStringProperty(dt != null ? dt.stripTrailingZeros().toPlainString() + " m²" : "-");
        });
        colCsDienCu.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDienCu()));
        colCsDienMoi.setCellValueFactory(c -> {
            ChiSoDienNuocDTO cs = c.getValue();
            return new SimpleStringProperty(cs.getMaChiSo() > 0 ? String.valueOf(cs.getDienMoi()) : "-");
        });
        colCsDienTieuThu.setCellValueFactory(c -> {
            ChiSoDienNuocDTO cs = c.getValue();
            return new SimpleStringProperty(cs.getMaChiSo() > 0 ? cs.getSoDienTieuThu() + " kWh" : "Chưa chốt");
        });
        colCsNuocCu.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNuocCu()));
        colCsNuocMoi.setCellValueFactory(c -> {
            ChiSoDienNuocDTO cs = c.getValue();
            return new SimpleStringProperty(cs.getMaChiSo() > 0 ? String.valueOf(cs.getNuocMoi()) : "-");
        });
        colCsNuocTieuThu.setCellValueFactory(c -> {
            ChiSoDienNuocDTO cs = c.getValue();
            return new SimpleStringProperty(cs.getMaChiSo() > 0 ? cs.getSoNuocTieuThu() + " m³" : "Chưa chốt");
        });
        colCsNgayChot.setCellValueFactory(c -> {
            ChiSoDienNuocDTO cs = c.getValue();
            if (cs.getMaChiSo() <= 0 || cs.getNgayChot() == null) {
                return new SimpleStringProperty("Chưa chốt");
            }
            return new SimpleStringProperty(cs.getNgayChot().format(DATE_FMT));
        });
        colCsTrangThaiHd.setCellValueFactory(c -> {
            String st = c.getValue().getTrangThaiHoaDon();
            return new SimpleStringProperty(st != null ? st : "Chưa tạo");
        });
        colCsTrangThaiHd.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("Đã thanh toán".equals(item)) {
                    setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                } else if ("Quá hạn".equals(item)) {
                    setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                } else if ("Thanh toán một phần".equals(item)) {
                    setStyle("-fx-text-fill: #1D4ED8; -fx-font-weight: bold;");
                } else if ("Chưa thanh toán".equals(item)) {
                    setStyle("-fx-text-fill: #B45309; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #64748B;");
                }
            }
        });

        tblChiSoDienNuoc.setItems(bangChotList);
        tblChiSoDienNuoc.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (!isSyncingRoomSelection && newVal != null) {
                populateChiSoForm(newVal);
            }
        });
    }

    private void updateDefaultHanChot() {
        Integer thang = cbKyThang.getValue();
        Integer nam = cbKyNam.getValue();
        if (thang != null && nam != null) {
            dpHanChot.setValue(LocalDate.of(nam, thang, 1).plusMonths(1).withDayOfMonth(10));
        }
    }

    private void loadBangChotKyHienTai(String reselectMaPhong) {
        Integer thang = cbKyThang.getValue();
        Integer nam = cbKyNam.getValue();
        if (thang == null || nam == null) {
            return;
        }

        try {
            List<ChiSoDienNuocDTO> list = chiSoService.layBangChotTheoKy(thang, nam);
            bangChotList.setAll(list);

            long daChotCount = list.stream().filter(cs -> cs.getMaChiSo() > 0).count();
            long daCoHdCount = list.stream().filter(cs -> cs.getMaHD() != null).count();
            lblBangChotSummary.setText(String.format("%d hộ đang ở • Đã chốt: %d • Đã có HĐ: %d",
                    list.size(), daChotCount, daCoHdCount));

            isSyncingRoomSelection = true;
            try {
                List<String> rooms = new ArrayList<>();
                for (ChiSoDienNuocDTO cs : list) {
                    rooms.add(cs.getMaPhong());
                }
                cbPhongChiSo.setItems(FXCollections.observableArrayList(rooms));

                ChiSoDienNuocDTO targetRow = null;
                if (reselectMaPhong != null) {
                    for (ChiSoDienNuocDTO cs : list) {
                        if (reselectMaPhong.equalsIgnoreCase(cs.getMaPhong())) {
                            targetRow = cs;
                            break;
                        }
                    }
                }
                if (targetRow == null && !list.isEmpty()) {
                    targetRow = list.get(0);
                }

                if (targetRow != null) {
                    tblChiSoDienNuoc.getSelectionModel().select(targetRow);
                    populateChiSoForm(targetRow);
                } else {
                    clearChiSoForm();
                }
            } finally {
                isSyncingRoomSelection = false;
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi tải bảng chốt chỉ số", e.getMessage());
        }
    }

    private void onRoomComboChanged(String maPhong) {
        for (ChiSoDienNuocDTO cs : bangChotList) {
            if (maPhong.equalsIgnoreCase(cs.getMaPhong())) {
                isSyncingRoomSelection = true;
                try {
                    tblChiSoDienNuoc.getSelectionModel().select(cs);
                    populateChiSoForm(cs);
                } finally {
                    isSyncingRoomSelection = false;
                }
                return;
            }
        }
    }

    private void populateChiSoForm(ChiSoDienNuocDTO cs) {
        isSyncingRoomSelection = true;
        try {
            cbPhongChiSo.setValue(cs.getMaPhong());
        } finally {
            isSyncingRoomSelection = false;
        }

        String chuHo = (cs.getTenChuHo() != null && !cs.getTenChuHo().isBlank()) ? cs.getTenChuHo() : "Chưa có chủ hộ";
        String hdStatus = cs.getTrangThaiHoaDon() != null ? cs.getTrangThaiHoaDon() : "Chưa có HĐ";
        lblSelectedRoomInfo.setText("Phòng " + cs.getMaPhong() + " • " + chuHo + " (" + hdStatus + ")");

        txtDienCu.setText(String.valueOf(cs.getDienCu()));
        txtNuocCu.setText(String.valueOf(cs.getNuocCu()));

        if (cs.getMaChiSo() > 0) {
            txtDienMoi.setText(String.valueOf(cs.getDienMoi()));
            txtNuocMoi.setText(String.valueOf(cs.getNuocMoi()));
            dpNgayChotChiSo.setValue(cs.getNgayChot() != null ? cs.getNgayChot() : LocalDate.now());
        } else {
            txtDienMoi.clear();
            txtNuocMoi.clear();
            dpNgayChotChiSo.setValue(LocalDate.now());
        }

        boolean locked = "Đã thanh toán".equals(cs.getTrangThaiHoaDon())
                || "Thanh toán một phần".equals(cs.getTrangThaiHoaDon());
        btnLuuChiSo.setDisable(locked);
        btnLuuVaSinhHoaDon.setDisable(locked);
        updateConsumptionPreview();
    }

    private void clearChiSoForm() {
        lblSelectedRoomInfo.setText("Chưa có hộ đang ở trong kỳ này");
        txtDienCu.clear();
        txtDienMoi.clear();
        txtNuocCu.clear();
        txtNuocMoi.clear();
        dpNgayChotChiSo.setValue(LocalDate.now());
        btnLuuChiSo.setDisable(true);
        btnLuuVaSinhHoaDon.setDisable(true);
        updateConsumptionPreview();
    }

    private void updateConsumptionPreview() {
        resetFieldHighlight(txtDienCu);
        resetFieldHighlight(txtDienMoi);
        resetFieldHighlight(txtNuocCu);
        resetFieldHighlight(txtNuocMoi);

        List<String> warnings = new ArrayList<>();

        evaluateUtilityPair(txtDienCu, txtDienMoi, lblDienTieuThu, "kWh", "điện", "#15803D", warnings);
        evaluateUtilityPair(txtNuocCu, txtNuocMoi, lblNuocTieuThu, "m³", "nước", "#0284C7", warnings);

        if (warnings.isEmpty()) {
            lblChiSoWarning.setVisible(false);
            lblChiSoWarning.setManaged(false);
            lblChiSoWarning.setText("");
        } else {
            lblChiSoWarning.setText("⚠ " + String.join(" | ", warnings));
            lblChiSoWarning.setVisible(true);
            lblChiSoWarning.setManaged(true);
        }
    }

    private void evaluateUtilityPair(
            TextField tfCu,
            TextField tfMoi,
            Label lblOut,
            String unit,
            String labelName,
            String okColor,
            List<String> warnings) {

        String rawCu = tfCu.getText() != null ? tfCu.getText().trim() : "";
        String rawMoi = tfMoi.getText() != null ? tfMoi.getText().trim() : "";

        if (rawMoi.isEmpty()) {
            lblOut.setText("Chưa nhập");
            lblOut.setStyle("-fx-text-fill: #64748B; -fx-font-weight: normal;");
            return;
        }

        int cu;
        try {
            cu = rawCu.isEmpty() ? 0 : Integer.parseInt(rawCu);
            if (cu < 0) {
                markFieldError(tfCu);
                lblOut.setText("Lỗi (< 0)");
                lblOut.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                warnings.add("Chỉ số " + labelName + " cũ phải >= 0");
                return;
            }
        } catch (NumberFormatException e) {
            markFieldError(tfCu);
            lblOut.setText("Sai số");
            lblOut.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            warnings.add("Chỉ số " + labelName + " cũ không phải số nguyên");
            return;
        }

        int moi;
        try {
            moi = Integer.parseInt(rawMoi);
        } catch (NumberFormatException e) {
            markFieldError(tfMoi);
            lblOut.setText("Sai số");
            lblOut.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            warnings.add("Chỉ số " + labelName + " mới không phải số nguyên");
            return;
        }

        if (moi < cu) {
            markFieldError(tfMoi);
            lblOut.setText("Lỗi (< cũ)");
            lblOut.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            warnings.add("Chỉ số " + labelName + " mới (" + moi + ") < chỉ số cũ (" + cu + ")");
            return;
        }

        int tieuThu = moi - cu;
        lblOut.setText(tieuThu + " " + unit);
        lblOut.setStyle("-fx-text-fill: " + okColor + "; -fx-font-weight: bold;");
    }

    private void markFieldError(TextField tf) {
        tf.setStyle("-fx-border-color: #DC2626; -fx-border-width: 1.5px; -fx-background-color: #FEF2F2;");
    }

    private void resetFieldHighlight(TextField tf) {
        tf.setStyle("");
    }

    private void loadVoluntaryFeesSection() {
        if (boxTuNguyenList == null) {
            return;
        }
        boxTuNguyenList.getChildren().clear();
        voluntaryFeeRows.clear();

        try {
            List<KhoanThuHienHanhDTO> voluntaryFees = khoanThuService.layDanhSachKhoanThu(
                    null, KhoanThuService.LOAI_TU_NGUYEN, Boolean.TRUE);
            if (voluntaryFees.isEmpty()) {
                Label empty = new Label("Hiện không có khoản quỹ tự nguyện nào đang áp dụng.");
                empty.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
                empty.setWrapText(true);
                boxTuNguyenList.getChildren().add(empty);
                return;
            }

            for (KhoanThuHienHanhDTO fee : voluntaryFees) {
                HBox row = new HBox(8.0);
                row.setAlignment(Pos.CENTER_LEFT);

                CheckBox chk = new CheckBox(fee.getTenKhoanThu());
                chk.setWrapText(true);
                chk.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(chk, Priority.ALWAYS);

                TextField tfAmount = new TextField();
                tfAmount.setPrefWidth(100.0);
                tfAmount.setPromptText("Số tiền");
                if (fee.getDonGiaHienTai() != null) {
                    tfAmount.setText(fee.getDonGiaHienTai().stripTrailingZeros().toPlainString());
                }
                tfAmount.disableProperty().bind(chk.selectedProperty().not());

                row.getChildren().addAll(chk, tfAmount);
                boxTuNguyenList.getChildren().add(row);
                voluntaryFeeRows.add(new VoluntaryFeeRow(fee.getMaKhoanThu(), fee.getTenKhoanThu(), chk, tfAmount));
            }
        } catch (SQLException e) {
            Label err = new Label("Không tải được danh sách quỹ tự nguyện: " + e.getMessage());
            err.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
            err.setWrapText(true);
            boxTuNguyenList.getChildren().add(err);
        }
    }

    private Map<Integer, BigDecimal> collectSelectedVoluntaryFees() {
        Map<Integer, BigDecimal> selected = new LinkedHashMap<>();
        for (VoluntaryFeeRow row : voluntaryFeeRows) {
            if (!row.checkBox.isSelected()) {
                continue;
            }
            BigDecimal amount = parseMoneyInput(
                    row.amountField.getText(),
                    "Số tiền đóng góp (" + row.tenKhoanThu + ")"
            );
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Số tiền đóng góp cho '" + row.tenKhoanThu + "' phải lớn hơn 0 (hoặc bỏ tích chọn).");
            }
            selected.put(row.maKhoanThu, amount);
        }
        return selected;
    }

    @FXML
    private void handleLoadKyDienNuoc() {
        loadBangChotKyHienTai(cbPhongChiSo.getValue());
        loadVoluntaryFeesSection();
    }

    @FXML
    private void handleLoadPreviousReading() {
        String maPhong = cbPhongChiSo.getValue();
        Integer thang = cbKyThang.getValue();
        Integer nam = cbKyNam.getValue();
        if (maPhong == null || maPhong.isBlank() || thang == null || nam == null) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn phòng và kỳ (Tháng/Năm).");
            return;
        }
        try {
            ChiSoDienNuocDTO prev = chiSoService.layChiSoKyTruoc(maPhong, thang, nam);
            if (prev == null) {
                txtDienCu.setText("0");
                txtNuocCu.setText("0");
                showAlert(Alert.AlertType.INFORMATION, "Chưa có dữ liệu kỳ trước",
                        "Phòng " + maPhong + " chưa có chỉ số kỳ trước. Đã đặt Điện cũ = 0, Nước cũ = 0.");
            } else {
                txtDienCu.setText(String.valueOf(prev.getDienMoi()));
                txtNuocCu.setText(String.valueOf(prev.getNuocMoi()));
                showAlert(Alert.AlertType.INFORMATION, "Đã nạp chỉ số kỳ trước",
                        String.format("Đã lấy chỉ số mới từ kỳ %02d/%d: Điện = %d, Nước = %d.",
                                prev.getThang(), prev.getNam(), prev.getDienMoi(), prev.getNuocMoi()));
            }
        } catch (IllegalArgumentException | SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi tra cứu kỳ trước", e.getMessage());
        }
    }

    @FXML
    private void handleLuuChiSo() {
        try {
            ChiSoDienNuocDTO dto = buildChiSoFromForm();
            ChiSoDienNuocDTO saved = chiSoService.luuChiSoDienNuoc(dto);
            loadBangChotKyHienTai(saved.getMaPhong());
            showAlert(Alert.AlertType.INFORMATION, "Lưu chỉ số thành công",
                    String.format("Đã lưu chỉ số phòng %s kỳ %02d/%d:\n• Điện: %d → %d (%d kWh)\n• Nước: %d → %d (%d m³)",
                            saved.getMaPhong(), saved.getThang(), saved.getNam(),
                            saved.getDienCu(), saved.getDienMoi(), saved.getSoDienTieuThu(),
                            saved.getNuocCu(), saved.getNuocMoi(), saved.getSoNuocTieuThu()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Không thể lưu chỉ số", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleLuuVaSinhHoaDon() {
        try {
            LocalDate hanChot = dpHanChot.getValue();
            if (hanChot == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu hạn chót", "Vui lòng chọn hạn chót thanh toán hóa đơn.");
                return;
            }

            Map<Integer, BigDecimal> voluntaryMap = collectSelectedVoluntaryFees();
            ChiSoDienNuocDTO dto = buildChiSoFromForm();
            ChiSoDienNuocDTO savedChiSo = chiSoService.luuChiSoDienNuoc(dto);

            KetQuaSinhHoaDonDTO kq = sinhHoaDonService.sinhHoaDonChoPhong(
                    savedChiSo.getMaPhong(),
                    savedChiSo.getThang(),
                    savedChiSo.getNam(),
                    hanChot,
                    savedChiSo.getNgayChot(),
                    voluntaryMap
            );

            loadBangChotKyHienTai(savedChiSo.getMaPhong());

            StringBuilder msg = new StringBuilder();
            msg.append(kq.getThongBao()).append("\n")
                    .append("• Phòng: ").append(kq.getMaPhong())
                    .append(" (Kỳ ").append(kq.getKyHoaDon()).append(")\n")
                    .append("• Hạn chót: ").append(kq.getHanChot().format(DATE_FMT)).append("\n")
                    .append("• Tổng tiền: ").append(ExportUtil.formatCurrency(kq.getTongTien())).append("\n\n")
                    .append("Chi tiết các khoản thu:");
            for (ChiTietHoaDonItem ct : kq.getChiTietList()) {
                msg.append("\n  - ").append(ct.getTenKhoanThu())
                        .append(": ").append(ct.getSoLuong().stripTrailingZeros().toPlainString())
                        .append(" ").append(ct.getDonViTinh())
                        .append(" × ").append(ExportUtil.formatCurrency(ct.getDonGiaApDung()))
                        .append(" = ").append(ExportUtil.formatCurrency(ct.getThanhTien()));
            }
            showAlert(Alert.AlertType.INFORMATION, "Sinh hóa đơn thành công", msg.toString());
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Không thể sinh hóa đơn", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleSinhHoaDonHangLoat() {
        Integer thang = cbKyThang.getValue();
        Integer nam = cbKyNam.getValue();
        LocalDate hanChot = dpHanChot.getValue();
        if (thang == null || nam == null) {
            showAlert(Alert.AlertType.WARNING, "Thiếu kỳ hóa đơn", "Vui lòng chọn Tháng và Năm.");
            return;
        }
        if (hanChot == null) {
            showAlert(Alert.AlertType.WARNING, "Thiếu hạn chót", "Vui lòng chọn hạn chót thanh toán.");
            return;
        }

        Map<Integer, BigDecimal> voluntaryMap;
        try {
            voluntaryMap = collectSelectedVoluntaryFees();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.WARNING, "Quỹ tự nguyện không hợp lệ", e.getMessage());
            return;
        }

        String ky = String.format("%02d/%d", thang, nam);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Sinh hóa đơn hàng loạt cho toàn bộ các hộ đang ở kỳ " + ky
                        + "\nHạn chót thanh toán: " + hanChot.format(DATE_FMT)
                        + "\nSố khoản quỹ tự nguyện được chọn: " + voluntaryMap.size()
                        + "\n\n(Hệ thống tự động bỏ qua phòng trống và không ghi đè hóa đơn đã thanh toán.)",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Xác nhận sinh hóa đơn hàng loạt");
        confirm.setHeaderText(null);

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.YES) {
            return;
        }

        try {
            List<KetQuaSinhHoaDonDTO> results = sinhHoaDonService.sinhHoaDonHangLoat(
                    thang, nam, hanChot, null, voluntaryMap);
            loadBangChotKyHienTai(cbPhongChiSo.getValue());
            showBatchInvoiceResultDialog(ky, results);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Không thể sinh hóa đơn hàng loạt", e.getMessage());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    private void showBatchInvoiceResultDialog(String ky, List<KetQuaSinhHoaDonDTO> results) {
        long created = results.stream().filter(r -> r.isThanhCong() && !r.isCapNhatLai()).count();
        long updated = results.stream().filter(r -> r.isThanhCong() && r.isCapNhatLai()).count();
        long skipped = results.stream().filter(r -> !r.isThanhCong()).count();

        StringBuilder sb = new StringBuilder();
        if (results.isEmpty()) {
            sb.append("Không có hộ đang ở nào để sinh hóa đơn trong kỳ ").append(ky).append(".");
        } else {
            for (KetQuaSinhHoaDonDTO r : results) {
                sb.append(r.isThanhCong() ? "[OK] " : "[BỎ QUA] ")
                        .append("Phòng ").append(r.getMaPhong());
                if (r.getTenChuHo() != null && !r.getTenChuHo().isBlank()) {
                    sb.append(" (").append(r.getTenChuHo()).append(")");
                }
                sb.append(": ").append(r.getThongBao());
                if (r.isThanhCong()) {
                    sb.append(" • Tổng: ").append(ExportUtil.formatCurrency(r.getTongTien()));
                }
                sb.append("\n");
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Kết quả sinh hóa đơn hàng loạt - Kỳ " + ky);
        alert.setHeaderText(String.format("Tạo mới: %d • Cập nhật lại: %d • Bỏ qua/Chưa chốt: %d",
                created, updated, skipped));

        TextArea textArea = new TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefWidth(560);
        textArea.setPrefHeight(260);
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }

    private ChiSoDienNuocDTO buildChiSoFromForm() {
        String maPhong = cbPhongChiSo.getValue();
        if (maPhong == null || maPhong.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phòng cần nhập chỉ số.");
        }
        Integer thang = cbKyThang.getValue();
        Integer nam = cbKyNam.getValue();
        if (thang == null || nam == null) {
            throw new IllegalArgumentException("Vui lòng chọn Tháng và Năm.");
        }

        int dienCu = parseIntField(txtDienCu.getText(), "Chỉ số điện cũ");
        int dienMoi = parseIntField(txtDienMoi.getText(), "Chỉ số điện mới");
        int nuocCu = parseIntField(txtNuocCu.getText(), "Chỉ số nước cũ");
        int nuocMoi = parseIntField(txtNuocMoi.getText(), "Chỉ số nước mới");

        ChiSoDienNuocDTO dto = new ChiSoDienNuocDTO();
        dto.setMaPhong(maPhong.trim());
        dto.setThang(thang);
        dto.setNam(nam);
        dto.setDienCu(dienCu);
        dto.setDienMoi(dienMoi);
        dto.setNuocCu(nuocCu);
        dto.setNuocMoi(nuocMoi);
        dto.setNgayChot(dpNgayChotChiSo.getValue() != null ? dpNgayChotChiSo.getValue() : LocalDate.now());
        return dto;
    }

    private int parseIntField(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldLabel + " phải là số nguyên hợp lệ.");
        }
    }

    private BigDecimal parseMoneyInput(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống.");
        }
        String cleaned = raw.replace("đ", "")
                .replace("₫", "")
                .replace("VND", "")
                .replaceAll("\\s+", "")
                .trim();

        if (cleaned.matches("^\\d{1,3}(\\.\\d{3})+$")) {
            cleaned = cleaned.replace(".", "");
        } else if (cleaned.matches("^\\d{1,3}(,\\d{3})+$")) {
            cleaned = cleaned.replace(",", "");
        } else {
            cleaned = cleaned.replace(",", ".");
        }

        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldLabel + " không hợp lệ.");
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

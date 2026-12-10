package vn.bluemoon.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import vn.bluemoon.model.NhanKhau;
import vn.bluemoon.repository.NhanKhauRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class NhanKhauController {

    private static final String ALL_HO_LABEL = "Tất cả hộ";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtSearchNk;
    @FXML private ComboBox<String> cbFilterHo;
    @FXML private CheckBox chkOnlyChuHo;

    @FXML private TableView<NhanKhau> tblNhanKhau;
    @FXML private TableColumn<NhanKhau, Integer> colMaNk;
    @FXML private TableColumn<NhanKhau, String> colPhongNk;
    @FXML private TableColumn<NhanKhau, String> colSoHoKhauNk;
    @FXML private TableColumn<NhanKhau, String> colHoTen;
    @FXML private TableColumn<NhanKhau, String> colCccd;
    @FXML private TableColumn<NhanKhau, String> colNgaySinh;
    @FXML private TableColumn<NhanKhau, String> colGioiTinh;
    @FXML private TableColumn<NhanKhau, String> colQuanHe;
    @FXML private TableColumn<NhanKhau, String> colChuHoBadge;
    @FXML private TableColumn<NhanKhau, String> colSdtNk;
    @FXML private TableColumn<NhanKhau, String> colDiaChiNk;

    private final NhanKhauRepository nhanKhauRepository = new NhanKhauRepository();
    private final ObservableList<NhanKhau> nhanKhauData = FXCollections.observableArrayList();
    private NhanKhau selectedNk;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupTableSelectionAndDoubleClick();
        reloadHoFilterOptions();
        loadNhanKhauList(null, null, false);
    }

    public void refreshData() {
        reloadHoFilterOptions();
        handleSearchNhanKhau();
    }

    public void reloadHoFilterOptions() {
        if (cbFilterHo == null) return;
        try {
            String current = cbFilterHo.getValue();
            ObservableList<String> items = FXCollections.observableArrayList(ALL_HO_LABEL);
            items.addAll(nhanKhauRepository.findHoGiaDinhOptions());
            cbFilterHo.setItems(items);
            if (current != null && items.contains(current)) {
                cbFilterHo.setValue(current);
            } else {
                cbFilterHo.setValue(ALL_HO_LABEL);
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", "Không thể tải danh sách hộ: " + e.getMessage());
        }
    }

    private Integer parseMaHoFromOption(String option) {
        if (option == null || ALL_HO_LABEL.equals(option) || !option.startsWith("#")) {
            return null;
        }
        int spaceIdx = option.indexOf(' ');
        String numPart = (spaceIdx > 1) ? option.substring(1, spaceIdx) : option.substring(1);
        try {
            return Integer.parseInt(numPart.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setupTableColumns() {
        colMaNk.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getMaNhanKhau()).asObject());
        colPhongNk.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaPhong()));
        colSoHoKhauNk.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSoHoKhau()));
        colHoTen.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHoTen()));
        colCccd.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCccd()));
        colNgaySinh.setCellValueFactory(cell -> {
            LocalDate d = cell.getValue().getNgaySinh();
            return new SimpleStringProperty(d != null ? d.format(DATE_FORMATTER) : "");
        });
        colGioiTinh.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGioiTinh()));
        colQuanHe.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getQuanHeChuHo()));
        colChuHoBadge.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isLaChuHo() ? "Chủ hộ" : "Thành viên"));
        colChuHoBadge.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("Chủ hộ".equals(item)) {
                    setStyle("-fx-text-fill: #1D4ED8; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #4B5563;");
                }
            }
        });
        colSdtNk.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSoDienThoai()));
        colDiaChiNk.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDiaChiThuongTru()));

        tblNhanKhau.setItems(nhanKhauData);
    }

    private void setupTableSelectionAndDoubleClick() {
        tblNhanKhau.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> selectedNk = newVal);

        tblNhanKhau.setRowFactory(tv -> {
            TableRow<NhanKhau> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    tblNhanKhau.getSelectionModel().select(row.getItem());
                    handleEditNhanKhauDialog();
                }
            });
            return row;
        });
    }

    private void loadNhanKhauList(String keyword, Integer maHo, boolean onlyChuHo) {
        try {
            boolean noFilter = (keyword == null || keyword.isBlank()) && maHo == null && !onlyChuHo;
            List<NhanKhau> results = noFilter
                    ? nhanKhauRepository.findAll()
                    : nhanKhauRepository.search(keyword, maHo, onlyChuHo);
            nhanKhauData.setAll(results);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", "Không thể tải danh sách nhân khẩu: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearchNhanKhau() {
        String kw = txtSearchNk != null ? txtSearchNk.getText() : null;
        Integer maHo = cbFilterHo != null ? parseMaHoFromOption(cbFilterHo.getValue()) : null;
        boolean onlyChuHo = chkOnlyChuHo != null && chkOnlyChuHo.isSelected();
        loadNhanKhauList(kw, maHo, onlyChuHo);
    }

    @FXML
    private void handleAddNhanKhauDialog() {
        Optional<NhanKhau> result = showNhanKhauFormDialog(null);
        result.ifPresent(nk -> {
            try {
                if (!validateBeforeSave(nk, null)) {
                    return;
                }
                nhanKhauRepository.insert(nk);
                handleSearchNhanKhau();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm nhân khẩu '" + nk.getHoTen() + "'.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi thêm nhân khẩu", e.getMessage());
            }
        });
    }

    @FXML
    private void handleEditNhanKhauDialog() {
        if (selectedNk == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn nhân khẩu", "Hãy chọn một nhân khẩu trên bảng để sửa.");
            return;
        }
        Optional<NhanKhau> result = showNhanKhauFormDialog(selectedNk);
        result.ifPresent(updated -> {
            try {
                if (!validateBeforeSave(updated, updated.getMaNhanKhau())) {
                    return;
                }
                nhanKhauRepository.update(updated);
                handleSearchNhanKhau();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật nhân khẩu #" + updated.getMaNhanKhau() + ".");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật nhân khẩu", e.getMessage());
            }
        });
    }

    private boolean validateBeforeSave(NhanKhau nk, Integer excludeId) throws SQLException {
        if (nk.getHoTen() == null || nk.getHoTen().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu họ tên", "Họ tên nhân khẩu không được để trống.");
            return false;
        }
        if (nk.getCccd() != null && !nk.getCccd().isBlank()
                && nhanKhauRepository.existsCccd(nk.getCccd(), excludeId)) {
            showAlert(Alert.AlertType.WARNING, "Trùng CCCD",
                    "CCCD '" + nk.getCccd().trim() + "' đã tồn tại trên hệ thống.");
            return false;
        }
        if (nk.getMaTK() != null && nhanKhauRepository.existsMaTK(nk.getMaTK(), excludeId)) {
            showAlert(Alert.AlertType.WARNING, "Tài khoản đã liên kết",
                    "Mã tài khoản #" + nk.getMaTK() + " đã được gán cho nhân khẩu khác.");
            return false;
        }
        if (nk.isLaChuHo() && nhanKhauRepository.hasChuHoInHo(nk.getMaHo(), excludeId)) {
            showAlert(Alert.AlertType.WARNING, "Hộ đã có chủ hộ",
                    "Hộ #" + nk.getMaHo() + " đã có chủ hộ. Hãy bỏ chọn 'Là chủ hộ' ở người cũ trước.");
            return false;
        }
        return true;
    }

    private Optional<NhanKhau> showNhanKhauFormDialog(NhanKhau existing) {
        boolean isEdit = (existing != null);
        Dialog<NhanKhau> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Sửa nhân khẩu #" + existing.getMaNhanKhau() : "Thêm nhân khẩu mới");
        dialog.setHeaderText(isEdit ? "Cập nhật thông tin nhân khẩu" : "Nhập thông tin nhân khẩu");

        ButtonType saveType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        ComboBox<String> cbHo = new ComboBox<>();
        try {
            cbHo.setItems(FXCollections.observableArrayList(nhanKhauRepository.findHoGiaDinhOptions()));
        } catch (SQLException ignored) {
        }
        if (isEdit) {
            for (String opt : cbHo.getItems()) {
                Integer id = parseMaHoFromOption(opt);
                if (id != null && id == existing.getMaHo()) {
                    cbHo.setValue(opt);
                    break;
                }
            }
        } else if (!cbHo.getItems().isEmpty()) {
            cbHo.setValue(cbHo.getItems().get(0));
        }

        TextField tfHoTen = new TextField(isEdit ? existing.getHoTen() : "");
        TextField tfCccd = new TextField(isEdit && existing.getCccd() != null ? existing.getCccd() : "");
        DatePicker dpNgaySinh = new DatePicker(isEdit ? existing.getNgaySinh() : null);

        ComboBox<String> cbGioiTinh = new ComboBox<>(FXCollections.observableArrayList("Nam", "Nữ", "Khác"));
        cbGioiTinh.setValue(isEdit && existing.getGioiTinh() != null ? existing.getGioiTinh() : "Nam");

        TextField tfQuanHe = new TextField(isEdit && existing.getQuanHeChuHo() != null ? existing.getQuanHeChuHo() : "");
        CheckBox chkLaChuHo = new CheckBox("Là chủ hộ");
        chkLaChuHo.setSelected(isEdit && existing.isLaChuHo());
        chkLaChuHo.selectedProperty().addListener((obs, oldV, newV) -> {
            if (Boolean.TRUE.equals(newV)) {
                tfQuanHe.setText("Chủ hộ");
                tfQuanHe.setDisable(true);
            } else {
                tfQuanHe.setDisable(false);
                if ("Chủ hộ".equals(tfQuanHe.getText().trim())) {
                    tfQuanHe.clear();
                }
            }
        });
        if (isEdit && existing.isLaChuHo()) {
            tfQuanHe.setDisable(true);
        }

        TextField tfSdt = new TextField(isEdit && existing.getSoDienThoai() != null ? existing.getSoDienThoai() : "");
        TextField tfSdtDuPhong = new TextField(isEdit && existing.getSdtDuPhong() != null ? existing.getSdtDuPhong() : "");
        TextField tfMaTK = new TextField(isEdit && existing.getMaTK() != null ? String.valueOf(existing.getMaTK()) : "");
        tfMaTK.setPromptText("Để trống nếu chưa có");
        TextField tfDiaChi = new TextField(isEdit && existing.getDiaChiThuongTru() != null ? existing.getDiaChiThuongTru() : "");

        grid.addRow(0, new Label("Hộ gia đình (*):"), cbHo);
        grid.addRow(1, new Label("Họ tên (*):"), tfHoTen);
        grid.addRow(2, new Label("CCCD:"), tfCccd);
        grid.addRow(3, new Label("Ngày sinh:"), dpNgaySinh);
        grid.addRow(4, new Label("Giới tính:"), cbGioiTinh);
        grid.addRow(5, new Label("Vai trò hộ:"), chkLaChuHo);
        grid.addRow(6, new Label("Quan hệ chủ hộ:"), tfQuanHe);
        grid.addRow(7, new Label("Số điện thoại:"), tfSdt);
        grid.addRow(8, new Label("SĐT dự phòng:"), tfSdtDuPhong);
        grid.addRow(9, new Label("Mã tài khoản (MaTK):"), tfMaTK);
        grid.addRow(10, new Label("Địa chỉ thường trú:"), tfDiaChi);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;

            Integer maHo = parseMaHoFromOption(cbHo.getValue());
            if (maHo == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu hộ gia đình", "Vui lòng chọn hộ gia đình.");
                return null;
            }
            if (tfHoTen.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Thiếu họ tên", "Vui lòng nhập họ tên nhân khẩu.");
                return null;
            }

            Integer maTK = null;
            String maTKText = tfMaTK.getText().trim();
            if (!maTKText.isEmpty()) {
                try {
                    maTK = Integer.parseInt(maTKText);
                } catch (NumberFormatException ex) {
                    showAlert(Alert.AlertType.WARNING, "Mã tài khoản không hợp lệ", "MaTK phải là số nguyên.");
                    return null;
                }
            }

            boolean laChuHo = chkLaChuHo.isSelected();
            String quanHe = laChuHo ? "Chủ hộ" : tfQuanHe.getText().trim();

            return new NhanKhau(
                    isEdit ? existing.getMaNhanKhau() : 0,
                    maHo,
                    maTK,
                    tfHoTen.getText().trim(),
                    tfCccd.getText().trim(),
                    dpNgaySinh.getValue(),
                    cbGioiTinh.getValue(),
                    quanHe,
                    laChuHo,
                    tfSdt.getText().trim(),
                    tfSdtDuPhong.getText().trim(),
                    tfDiaChi.getText().trim(),
                    isEdit ? existing.getNgayTao() : null
            );
        });

        return dialog.showAndWait();
    }

    @FXML
    private void handleDeleteNhanKhau() {
        if (selectedNk == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn nhân khẩu", "Hãy chọn một nhân khẩu trên bảng để xóa.");
            return;
        }

        int id = selectedNk.getMaNhanKhau();
        String ten = selectedNk.getHoTen();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa nhân khẩu '" + ten + "' (#" + id + ") không?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Xác nhận xóa nhân khẩu");
        confirm.setHeaderText(null);

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.YES) {
            return;
        }

        try {
            if (nhanKhauRepository.hasBienDong(id)) {
                showAlert(Alert.AlertType.WARNING, "Không thể xóa",
                        "Nhân khẩu '" + ten + "' đang có lịch sử biến động nhân khẩu. Không nên xóa trực tiếp.");
                return;
            }
            nhanKhauRepository.delete(id);
            handleSearchNhanKhau();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa nhân khẩu '" + ten + "'.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xóa nhân khẩu", e.getMessage());
        }
    }

    @FXML
    private void handleExportTamTru() {
        NhanKhau selected = tblNhanKhau.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn nhân khẩu", "Vui lòng chọn một nhân khẩu để xuất khai báo tạm trú.");
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Lưu phiếu khai báo tạm trú");
        fileChooser.setInitialFileName("PhieuKhaiBaoTamTru_" + safeFileName(selected.getHoTen()) + ".html");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Biểu mẫu HTML in ấn (*.html)", "*.html")
        );

        javafx.stage.Window owner = tblNhanKhau.getScene() != null ? tblNhanKhau.getScene().getWindow() : null;
        java.io.File targetFile = fileChooser.showSaveDialog(owner);
        if (targetFile == null) {
            return;
        }

        String content = buildTamTruHtmlTemplate(selected);
        try {
            java.nio.file.Files.writeString(targetFile.toPath(), content, java.nio.charset.StandardCharsets.UTF_8);
            showAlert(Alert.AlertType.INFORMATION, "Xuất thành công",
                    "Đã xuất biểu mẫu khai báo tạm trú tại:\n" + targetFile.getAbsolutePath()
                            + "\n\nBạn có thể mở file bằng trình duyệt và nhấn Ctrl + P để in hoặc lưu PDF.");
        } catch (java.io.IOException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xuất file", "Không thể ghi file khai báo tạm trú: " + e.getMessage());
        }
    }

    private String safeFileName(String name) {
        if (name == null || name.isBlank()) {
            return "NhanKhau";
        }
        return name.trim().replaceAll("[^a-zA-Z0-9._-]+", "_");
    }

    private String buildTamTruHtmlTemplate(NhanKhau nk) {
        java.time.LocalDate today = java.time.LocalDate.now();
        String ngaySinh = nk.getNgaySinh() != null ? nk.getNgaySinh().toString() : "....................";
        String vaiTro = nk.isLaChuHo() ? "Chủ hộ" : "Thành viên hộ gia đình";

        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <title>Tờ khai thay đổi thông tin cư trú - %s</title>
                    <style>
                        body { font-family: "Times New Roman", serif; font-size: 14pt; line-height: 1.5; margin: 40px auto; max-width: 780px; color: #000; }
                        .header { text-align: center; font-weight: bold; }
                        .header p { margin: 2px 0; }
                        .divider { width: 180px; border-top: 1px solid #000; margin: 4px auto 18px auto; }
                        .title { text-align: center; font-weight: bold; font-size: 16pt; margin: 16px 0 4px 0; }
                        .subtitle { text-align: center; font-style: italic; margin-bottom: 20px; }
                        .kinh-gui { margin-bottom: 16px; }
                        table { width: 100%%; border-collapse: collapse; margin: 12px 0 18px 0; }
                        td, th { border: 1px solid #000; padding: 8px 10px; vertical-align: top; }
                        td.label { width: 34%%; font-weight: bold; background: #f9f9f9; }
                        .signatures { width: 100%%; border: none; margin-top: 28px; }
                        .signatures td { border: none; text-align: center; width: 50%%; }
                        @media print { body { margin: 15mm; } }
                    </style>
                </head>
                <body>
                    <div class="header">
                        <p>CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</p>
                        <p>Độc lập - Tự do - Hạnh phúc</p>
                        <div class="divider"></div>
                    </div>

                    <div class="title">TỜ KHAI ĐĂNG KÝ TẠM TRÚ CƯ DÂN</div>
                    <div class="subtitle">(Trích xuất từ Hệ thống Quản lý Chung cư BlueMoon)</div>

                    <div class="kinh-gui">
                        <strong>Kính gửi:</strong> Ban Quản lý Chung cư BlueMoon / Công an phường sở tại
                    </div>

                    <table>
                        <tr>
                            <td class="label">1. Họ và tên người khai báo</td>
                            <td>%s</td>
                        </tr>
                        <tr>
                            <td class="label">2. Ngày, tháng, năm sinh</td>
                            <td>%s &nbsp;&nbsp;&nbsp;|&nbsp;&nbsp;&nbsp; <strong>Giới tính:</strong> %s</td>
                        </tr>
                        <tr>
                            <td class="label">3. Số định danh cá nhân / CCCD</td>
                            <td>%s</td>
                        </tr>
                        <tr>
                            <td class="label">4. Số điện thoại liên hệ</td>
                            <td>%s</td>
                        </tr>
                        <tr>
                            <td class="label">5. Nơi thường trú</td>
                            <td>%s</td>
                        </tr>
                        <tr>
                            <td class="label">6. Nơi đề nghị đăng ký tạm trú</td>
                            <td>Căn hộ/Phòng <strong>%s</strong> - Chung cư BlueMoon (Số hộ khẩu: %s)</td>
                        </tr>
                        <tr>
                            <td class="label">7. Quan hệ với chủ hộ</td>
                            <td>%s (%s)</td>
                        </tr>
                        <tr>
                            <td class="label">8. Thời hạn tạm trú</td>
                            <td>Từ ngày ....../....../20.... đến ngày ....../....../20....</td>
                        </tr>
                        <tr>
                            <td class="label">9. Nội dung đề nghị</td>
                            <td>Đăng ký thông tin tạm trú tại chung cư BlueMoon theo quy định hiện hành.</td>
                        </tr>
                    </table>

                    <table class="signatures">
                        <tr>
                            <td>
                                <strong>XÁC NHẬN CỦA CHỦ HỘ / BQL</strong><br>
                                <em>(Ký, ghi rõ họ tên)</em>
                            </td>
                            <td>
                                <em>Ngày %02d tháng %02d năm %d</em><br>
                                <strong>NGƯỜI KÊ KHAI</strong><br>
                                <em>(Ký, ghi rõ họ tên)</em>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(nk.getHoTen()),
                escapeHtml(nk.getHoTen()),
                escapeHtml(ngaySinh),
                escapeHtml(nk.getGioiTinh()),
                escapeHtml(nk.getCccd()),
                escapeHtml(nk.getSoDienThoai()),
                escapeHtml(nk.getDiaChiThuongTru()),
                escapeHtml(nk.getMaPhong()),
                escapeHtml(nk.getSoHoKhau()),
                escapeHtml(nk.getQuanHeChuHo()),
                escapeHtml(vaiTro),
                today.getDayOfMonth(),
                today.getMonthValue(),
                today.getYear()
        );
    }

    private String escapeHtml(String value) {
        if (value == null || value.isBlank()) {
            return "........................................";
        }
        return value.trim()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
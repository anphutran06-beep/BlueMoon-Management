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
import javafx.scene.layout.StackPane;
import vn.bluemoon.model.HoGiaDinh;
import vn.bluemoon.repository.HoGiaDinhRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class HoGiaDinhController {

    private static final List<String> TRANG_THAI_LIST = List.of("Đang ở", "Đã chuyển đi");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbFilterTrangThai;

    @FXML private TableView<HoGiaDinh> tblHoGiaDinh;
    @FXML private TableColumn<HoGiaDinh, Integer> colMaHo;
    @FXML private TableColumn<HoGiaDinh, String> colMaPhong;
    @FXML private TableColumn<HoGiaDinh, String> colSoHoKhau;
    @FXML private TableColumn<HoGiaDinh, String> colChuHo;
    @FXML private TableColumn<HoGiaDinh, String> colSdtChuHo;
    @FXML private TableColumn<HoGiaDinh, String> colNgayDangKy;
    @FXML private TableColumn<HoGiaDinh, String> colTrangThaiHo;
    @FXML private TableColumn<HoGiaDinh, String> colGhiChu;

    @FXML private ComboBox<String> cbMaPhongQuick;
    @FXML private TextField txtSoHoKhauQuick;
    @FXML private ComboBox<String> cbTrangThaiHoQuick;
    @FXML private CheckBox chkSyncPhongQuick;

    private final HoGiaDinhRepository hoGiaDinhRepository = new HoGiaDinhRepository();
    private final ObservableList<HoGiaDinh> hoGiaDinhData = FXCollections.observableArrayList();
    private HoGiaDinh selectedHo;

    @FXML
    public void initialize() {
        setupComboBoxes();
        setupTableColumns();
        setupTableSelectionAndDoubleClick();
        reloadRoomOptions();
        loadHoGiaDinhList(null, null);
    }

    private void setupComboBoxes() {
        ObservableList<String> filterOptions = FXCollections.observableArrayList("Tất cả");
        filterOptions.addAll(TRANG_THAI_LIST);
        cbFilterTrangThai.setItems(filterOptions);
        cbFilterTrangThai.setValue("Tất cả");

        cbTrangThaiHoQuick.setItems(FXCollections.observableArrayList(TRANG_THAI_LIST));
        cbTrangThaiHoQuick.setValue("Đang ở");

        if (chkSyncPhongQuick != null) {
            chkSyncPhongQuick.setSelected(true);
        }
    }

    private void reloadRoomOptions() {
        try {
            List<String> rooms = hoGiaDinhRepository.findAllMaPhong();
            String current = cbMaPhongQuick.getValue();
            cbMaPhongQuick.setItems(FXCollections.observableArrayList(rooms));
            if (current != null && rooms.contains(current)) {
                cbMaPhongQuick.setValue(current);
            } else if (!rooms.isEmpty()) {
                cbMaPhongQuick.setValue(rooms.get(0));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", "Không thể tải danh sách phòng: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        colMaHo.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getMaHo()).asObject());
        colMaPhong.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaPhong()));
        colSoHoKhau.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSoHoKhau()));
        colChuHo.setCellValueFactory(cell -> {
            String chuHo = cell.getValue().getTenChuHo();
            return new SimpleStringProperty((chuHo == null || chuHo.isBlank()) ? "(Chưa gán chủ hộ)" : chuHo);
        });
        colSdtChuHo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSdtChuHo()));
        colNgayDangKy.setCellValueFactory(cell -> {
            LocalDate d = cell.getValue().getNgayDangKy();
            return new SimpleStringProperty(d != null ? d.format(DATE_FORMATTER) : "");
        });

        colTrangThaiHo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTrangThaiHo()));
        colTrangThaiHo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("Đang ở".equals(item)) {
                    setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #6B7280; -fx-font-weight: bold;");
                }
            }
        });

        colGhiChu.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGhiChu()));
        tblHoGiaDinh.setItems(hoGiaDinhData);
    }

    private void setupTableSelectionAndDoubleClick() {
        tblHoGiaDinh.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedHo = newVal;
            if (newVal != null) {
                cbMaPhongQuick.setValue(newVal.getMaPhong());
                txtSoHoKhauQuick.setText(newVal.getSoHoKhau() != null ? newVal.getSoHoKhau() : "");
                cbTrangThaiHoQuick.setValue(newVal.getTrangThaiHo());
            } else {
                clearQuickForm();
            }
        });

        tblHoGiaDinh.setRowFactory(tv -> {
            TableRow<HoGiaDinh> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    tblHoGiaDinh.getSelectionModel().select(row.getItem());
                    handleEditHoDialog();
                }
            });
            return row;
        });
    }

    private void clearQuickForm() {
        txtSoHoKhauQuick.clear();
        cbTrangThaiHoQuick.setValue("Đang ở");
    }

    private boolean isSyncPhongEnabled() {
        return chkSyncPhongQuick == null || chkSyncPhongQuick.isSelected();
    }

    private void loadHoGiaDinhList(String keyword, String trangThaiHo) {
        try {
            List<HoGiaDinh> results = (keyword == null && (trangThaiHo == null || "Tất cả".equals(trangThaiHo)))
                    ? hoGiaDinhRepository.findAll()
                    : hoGiaDinhRepository.search(keyword, trangThaiHo);
            hoGiaDinhData.setAll(results);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", "Không thể tải danh sách hộ gia đình: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        loadHoGiaDinhList(txtSearch.getText(), cbFilterTrangThai.getValue());
    }

    @FXML
    private void handleAddHoDialog() {
        reloadRoomOptions();
        Optional<HoGiaDinh> result = showHoFormDialog(null);
        result.ifPresent(ho -> {
            try {
                if (hoGiaDinhRepository.existsSoHoKhau(ho.getSoHoKhau(), null)) {
                    showAlert(Alert.AlertType.WARNING, "Trùng số hộ khẩu",
                            "Số hộ khẩu '" + ho.getSoHoKhau().trim() + "' đã tồn tại.");
                    return;
                }
                if ("Đang ở".equals(ho.getTrangThaiHo())
                        && hoGiaDinhRepository.hasActiveHouseholdInRoom(ho.getMaPhong(), null)) {
                    showAlert(Alert.AlertType.WARNING, "Phòng đã có hộ đang ở",
                            "Phòng '" + ho.getMaPhong() + "' đang có hộ ở trạng thái 'Đang ở'. Hãy chuyển hộ cũ sang 'Đã chuyển đi' trước.");
                    return;
                }

                hoGiaDinhRepository.insert(ho, isSyncPhongEnabled());
                handleSearch();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm hộ gia đình cho phòng " + ho.getMaPhong() + ".");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi thêm hộ gia đình", e.getMessage());
            }
        });
    }

    @FXML
    private void handleOpenNhanKhauWindow() {
        java.net.URL resource = getClass().getResource("/fxml/NhanKhauTab.fxml");
        if (resource == null) {
            showAlert(Alert.AlertType.ERROR, "Thiếu file FXML", "Không tìm thấy /fxml/NhanKhauTab.fxml.");
            return;
        }
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(resource);
            javafx.scene.Parent root = loader.load();

            NhanKhauController nkController = loader.getController();
            if (nkController != null) {
                nkController.refreshData();
            }

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Quản lý Nhân khẩu");
            stage.setScene(new javafx.scene.Scene(root, 1020, 680));
            if (tblHoGiaDinh != null && tblHoGiaDinh.getScene() != null) {
                stage.initOwner(tblHoGiaDinh.getScene().getWindow());
            }
            stage.show();
        } catch (java.io.IOException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi mở màn Nhân khẩu", e.getMessage());
        }
    }

    @FXML
    private void handleEditHoDialog() {
        if (selectedHo == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn hộ", "Hãy chọn một hộ gia đình trên bảng để sửa chi tiết.");
            return;
        }

        reloadRoomOptions();
        String oldMaPhong = selectedHo.getMaPhong();
        Optional<HoGiaDinh> result = showHoFormDialog(selectedHo);
        result.ifPresent(updated -> {
            try {
                if (hoGiaDinhRepository.existsSoHoKhau(updated.getSoHoKhau(), updated.getMaHo())) {
                    showAlert(Alert.AlertType.WARNING, "Trùng số hộ khẩu",
                            "Số hộ khẩu '" + updated.getSoHoKhau().trim() + "' đã được hộ khác sử dụng.");
                    return;
                }
                if ("Đang ở".equals(updated.getTrangThaiHo())
                        && hoGiaDinhRepository.hasActiveHouseholdInRoom(updated.getMaPhong(), updated.getMaHo())) {
                    showAlert(Alert.AlertType.WARNING, "Phòng đã có hộ đang ở",
                            "Phòng '" + updated.getMaPhong() + "' đang có hộ khác ở trạng thái 'Đang ở'.");
                    return;
                }

                hoGiaDinhRepository.update(updated, oldMaPhong, isSyncPhongEnabled());
                handleSearch();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật hộ #" + updated.getMaHo() + ".");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật hộ gia đình", e.getMessage());
            }
        });
    }

    private Optional<HoGiaDinh> showHoFormDialog(HoGiaDinh existing) {
        boolean isEdit = (existing != null);
        Dialog<HoGiaDinh> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Sửa hộ gia đình #" + existing.getMaHo() : "Thêm hộ gia đình mới");
        dialog.setHeaderText(isEdit ? "Cập nhật thông tin hộ gia đình" : "Nhập thông tin hộ gia đình");

        ButtonType saveType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        ComboBox<String> cbPhong = new ComboBox<>();
        try {
            cbPhong.setItems(FXCollections.observableArrayList(hoGiaDinhRepository.findAllMaPhong()));
        } catch (SQLException ignored) {
        }
        if (isEdit) {
            cbPhong.setValue(existing.getMaPhong());
        } else if (!cbPhong.getItems().isEmpty()) {
            cbPhong.setValue(cbPhong.getItems().get(0));
        }

        TextField tfSoHoKhau = new TextField(isEdit && existing.getSoHoKhau() != null ? existing.getSoHoKhau() : "");
        tfSoHoKhau.setPromptText("VD: SHK-2026-010");

        DatePicker dpNgayDangKy = new DatePicker(
                isEdit && existing.getNgayDangKy() != null ? existing.getNgayDangKy() : LocalDate.now()
        );

        ComboBox<String> cbTrangThai = new ComboBox<>(FXCollections.observableArrayList(TRANG_THAI_LIST));
        cbTrangThai.setValue(isEdit && existing.getTrangThaiHo() != null ? existing.getTrangThaiHo() : "Đang ở");

        TextField tfGhiChu = new TextField(isEdit && existing.getGhiChu() != null ? existing.getGhiChu() : "");
        tfGhiChu.setPromptText("Ghi chú (tùy chọn)");

        grid.addRow(0, new Label("Mã phòng (*):"), cbPhong);
        grid.addRow(1, new Label("Số hộ khẩu:"), tfSoHoKhau);
        grid.addRow(2, new Label("Ngày đăng ký (*):"), dpNgayDangKy);
        grid.addRow(3, new Label("Trạng thái hộ (*):"), cbTrangThai);
        grid.addRow(4, new Label("Ghi chú:"), tfGhiChu);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            String maPhong = cbPhong.getValue();
            if (maPhong == null || maPhong.isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Thiếu mã phòng", "Vui lòng chọn mã phòng.");
                return null;
            }
            LocalDate ngayDk = dpNgayDangKy.getValue();
            if (ngayDk == null) {
                showAlert(Alert.AlertType.WARNING, "Thiếu ngày đăng ký", "Vui lòng chọn ngày đăng ký.");
                return null;
            }

            return isEdit
                    ? new HoGiaDinh(
                    existing.getMaHo(),
                    maPhong,
                    tfSoHoKhau.getText().trim(),
                    ngayDk,
                    cbTrangThai.getValue(),
                    tfGhiChu.getText().trim()
            )
                    : new HoGiaDinh(
                    0,
                    maPhong,
                    tfSoHoKhau.getText().trim(),
                    ngayDk,
                    cbTrangThai.getValue(),
                    tfGhiChu.getText().trim()
            );
        });

        return dialog.showAndWait();
    }

    @FXML
    private void handleSaveQuickUpdate() {
        if (selectedHo == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn hộ", "Hãy chọn một hộ gia đình trên bảng để cập nhật nhanh.");
            return;
        }
        String maPhong = cbMaPhongQuick.getValue();
        String trangThai = cbTrangThaiHoQuick.getValue();
        if (maPhong == null || maPhong.isBlank() || trangThai == null || trangThai.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn phòng và trạng thái hộ.");
            return;
        }

        String soHoKhau = txtSoHoKhauQuick.getText().trim();
        try {
            if (hoGiaDinhRepository.existsSoHoKhau(soHoKhau, selectedHo.getMaHo())) {
                showAlert(Alert.AlertType.WARNING, "Trùng số hộ khẩu",
                        "Số hộ khẩu '" + soHoKhau + "' đã được hộ khác sử dụng.");
                return;
            }
            if ("Đang ở".equals(trangThai)
                    && hoGiaDinhRepository.hasActiveHouseholdInRoom(maPhong, selectedHo.getMaHo())) {
                showAlert(Alert.AlertType.WARNING, "Phòng đã có hộ đang ở",
                        "Phòng '" + maPhong + "' đang có hộ khác ở trạng thái 'Đang ở'.");
                return;
            }

            HoGiaDinh updated = new HoGiaDinh(
                    selectedHo.getMaHo(),
                    maPhong,
                    soHoKhau,
                    selectedHo.getNgayDangKy(),
                    trangThai,
                    selectedHo.getGhiChu()
            );
            String oldMaPhong = selectedHo.getMaPhong();
            hoGiaDinhRepository.update(updated, oldMaPhong, isSyncPhongEnabled());
            handleSearch();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật hộ #" + updated.getMaHo() + ".");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteHo() {
        if (selectedHo == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn hộ", "Hãy chọn một hộ gia đình trên bảng để xóa.");
            return;
        }

        int maHo = selectedHo.getMaHo();
        String maPhong = selectedHo.getMaPhong();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa hộ #" + maHo + " (Phòng " + maPhong + ") không?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Xác nhận xóa hộ gia đình");
        confirm.setHeaderText(null);

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.YES) {
            return;
        }

        try {
            if (hoGiaDinhRepository.hasRelatedRecords(maHo)) {
                showAlert(Alert.AlertType.WARNING, "Không thể xóa",
                        "Hộ #" + maHo + " đang có nhân khẩu hoặc hóa đơn liên kết. Hãy chuyển trạng thái sang 'Đã chuyển đi' thay vì xóa.");
                return;
            }
            hoGiaDinhRepository.delete(maHo, maPhong, isSyncPhongEnabled());
            clearQuickForm();
            handleSearch();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa hộ #" + maHo + ".");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xóa hộ gia đình", e.getMessage());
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

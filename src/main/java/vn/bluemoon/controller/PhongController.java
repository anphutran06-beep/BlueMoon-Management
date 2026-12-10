package vn.bluemoon.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import vn.bluemoon.model.Phong;
import vn.bluemoon.repository.PhongRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PhongController {

    private static final List<String> TRANG_THAI_LIST = List.of("Còn trống", "Đang sử dụng", "Bảo trì");

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbFilterTrangThai;

    @FXML private TableView<Phong> tblPhong;
    @FXML private TableColumn<Phong, String> colMaPhong;
    @FXML private TableColumn<Phong, Integer> colTang;
    @FXML private TableColumn<Phong, BigDecimal> colDienTich;
    @FXML private TableColumn<Phong, String> colGiaCoBan;
    @FXML private TableColumn<Phong, String> colTrangThai;
    @FXML private TableColumn<Phong, String> colGhiChu;

    @FXML private TextField txtSoPhong;
    @FXML private TextField txtDienTich;
    @FXML private ComboBox<String> cbTrangThai;

    private final PhongRepository phongRepository = new PhongRepository();
    private final ObservableList<Phong> phongData = FXCollections.observableArrayList();
    private Phong selectedPhong;

    @FXML
    public void initialize() {
        setupComboBoxes();
        setupTableColumns();
        setupTableSelection();
        loadPhongList(null, null);
    }

    private void setupComboBoxes() {
        ObservableList<String> filterOptions = FXCollections.observableArrayList("Tất cả");
        filterOptions.addAll(TRANG_THAI_LIST);
        cbFilterTrangThai.setItems(filterOptions);
        cbFilterTrangThai.setValue("Tất cả");

        cbTrangThai.setItems(FXCollections.observableArrayList(TRANG_THAI_LIST));
        cbTrangThai.setValue("Còn trống");
    }

    private void setupTableColumns() {
        NumberFormat vndFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        colMaPhong.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMaPhong()));
        colTang.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getTang()).asObject());
        colDienTich.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getDienTich()));
        colGiaCoBan.setCellValueFactory(cell -> {
            BigDecimal gia = cell.getValue().getGiaCoBan();
            return new SimpleStringProperty(gia != null ? vndFormat.format(gia) : "0 ₫");
        });
        colTrangThai.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTrangThai()));
        colGhiChu.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGhiChu()));

        tblPhong.setItems(phongData);
    }

    private void setupTableSelection() {
        tblPhong.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedPhong = newVal;
            if (newVal != null) {
                txtSoPhong.setText(newVal.getMaPhong());
                txtSoPhong.setDisable(true);
                txtDienTich.setText(newVal.getDienTich() != null ? newVal.getDienTich().toPlainString() : "");
                cbTrangThai.setValue(newVal.getTrangThai());
            } else {
                clearQuickForm();
            }
        });
    }

    private void clearQuickForm() {
        txtSoPhong.setDisable(false);
        txtSoPhong.clear();
        txtDienTich.clear();
        cbTrangThai.setValue("Còn trống");
    }

    private void loadPhongList(String keyword, String trangThai) {
        try {
            List<Phong> results = (keyword == null && (trangThai == null || "Tất cả".equals(trangThai)))
                    ? phongRepository.findAll()
                    : phongRepository.search(keyword, trangThai);
            phongData.setAll(results);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", "Không thể tải danh sách phòng: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        loadPhongList(txtSearch.getText(), cbFilterTrangThai.getValue());
    }

    @FXML
    private void handleAddPhongDialog() {
        Dialog<Phong> dialog = new Dialog<>();
        dialog.setTitle("Thêm phòng mới");
        dialog.setHeaderText("Nhập thông tin căn hộ / phòng");

        ButtonType saveType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField tfMaPhong = new TextField();
        tfMaPhong.setPromptText("VD: P303");
        TextField tfTang = new TextField();
        tfTang.setPromptText("VD: 3");
        TextField tfDienTich = new TextField();
        tfDienTich.setPromptText("VD: 70.00");
        TextField tfGiaCoBan = new TextField();
        tfGiaCoBan.setPromptText("VD: 8500000");
        TextField tfDiaChi = new TextField("Tòa A - Chung cư BlueMoon");
        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList(TRANG_THAI_LIST));
        cbStatus.setValue("Còn trống");
        TextField tfGhiChu = new TextField();
        tfGhiChu.setPromptText("Ghi chú (tùy chọn)");

        grid.addRow(0, new Label("Mã phòng (*):"), tfMaPhong);
        grid.addRow(1, new Label("Tầng (*):"), tfTang);
        grid.addRow(2, new Label("Diện tích m² (*):"), tfDienTich);
        grid.addRow(3, new Label("Giá cơ bản (*):"), tfGiaCoBan);
        grid.addRow(4, new Label("Trạng thái (*):"), cbStatus);
        grid.addRow(5, new Label("Địa chỉ:"), tfDiaChi);
        grid.addRow(6, new Label("Ghi chú:"), tfGhiChu);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            String ma = tfMaPhong.getText().trim().toUpperCase(Locale.ROOT);
            if (ma.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Mã phòng không được để trống.");
                return null;
            }
            try {
                int tang = Integer.parseInt(tfTang.getText().trim());
                BigDecimal dienTich = new BigDecimal(tfDienTich.getText().trim());
                BigDecimal giaCoBan = tfGiaCoBan.getText().trim().isEmpty()
                        ? BigDecimal.ZERO
                        : new BigDecimal(tfGiaCoBan.getText().trim());

                if (dienTich.compareTo(BigDecimal.ZERO) <= 0 || giaCoBan.compareTo(BigDecimal.ZERO) < 0) {
                    showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", "Diện tích phải > 0 và giá cơ bản >= 0.");
                    return null;
                }

                return new Phong(
                        ma,
                        tfDiaChi.getText().trim(),
                        tang,
                        dienTich,
                        giaCoBan,
                        cbStatus.getValue(),
                        tfGhiChu.getText().trim()
                );
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Sai định dạng số", "Tầng, diện tích và giá cơ bản phải là số hợp lệ.");
                return null;
            }
        });

        Optional<Phong> result = dialog.showAndWait();
        result.ifPresent(phong -> {
            try {
                if (phongRepository.existsById(phong.getMaPhong())) {
                    showAlert(Alert.AlertType.WARNING, "Trùng mã phòng", "Mã phòng '" + phong.getMaPhong() + "' đã tồn tại.");
                    return;
                }
                phongRepository.insert(phong);
                handleSearch();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm phòng " + phong.getMaPhong() + ".");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi thêm phòng", e.getMessage());
            }
        });
    }

    @FXML
    private void handleSaveUpdate() {
        if (selectedPhong == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn phòng", "Hãy chọn một phòng trên bảng để cập nhật.");
            return;
        }

        BigDecimal dienTich;
        try {
            dienTich = new BigDecimal(txtDienTich.getText().trim());
            if (dienTich.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", "Diện tích phải lớn hơn 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Sai định dạng", "Diện tích không hợp lệ.");
            return;
        }

        String trangThaiMoi = cbTrangThai.getValue();
        if (trangThaiMoi == null || trangThaiMoi.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu trạng thái", "Vui lòng chọn trạng thái phòng.");
            return;
        }

        Phong updated = new Phong(
                selectedPhong.getMaPhong(),
                selectedPhong.getDiaChi(),
                selectedPhong.getTang(),
                dienTich,
                selectedPhong.getGiaCoBan(),
                trangThaiMoi,
                selectedPhong.getGhiChu()
        );

        try {
            phongRepository.update(updated);
            handleSearch();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật phòng " + updated.getMaPhong() + ".");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật", e.getMessage());
        }
    }

    @FXML
    private void handleDeletePhong() {
        if (selectedPhong == null) {
            showAlert(Alert.AlertType.WARNING, "Chưa chọn phòng", "Hãy chọn một phòng trên bảng để xóa.");
            return;
        }

        String ma = selectedPhong.getMaPhong();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa phòng '" + ma + "' không?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Xác nhận xóa phòng");
        confirm.setHeaderText(null);

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.YES) {
            return;
        }

        try {
            if (phongRepository.hasRelatedRecords(ma)) {
                showAlert(Alert.AlertType.WARNING, "Không thể xóa",
                        "Phòng '" + ma + "' đang có dữ liệu hộ gia đình hoặc chỉ số điện nước liên kết.");
                return;
            }
            phongRepository.delete(ma);
            clearQuickForm();
            handleSearch();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa phòng " + ma + ".");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xóa phòng", e.getMessage());
        }
    }

    @FXML
    private void handleOpenFloorMap() {
        java.net.URL resource = getClass().getResource("/fxml/SoDoTangView.fxml");
        if (resource == null) {
            showAlert(Alert.AlertType.ERROR, "Thiếu file FXML", "Không tìm thấy /fxml/SoDoTangView.fxml.");
            return;
        }
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(resource);
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Sơ đồ tầng");
            stage.setScene(new javafx.scene.Scene(root, 1020, 680));
            if (tblPhong != null && tblPhong.getScene() != null) {
                stage.initOwner(tblPhong.getScene().getWindow());
            }
            stage.show();
        } catch (java.io.IOException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi mở Sơ đồ tầng", e.getMessage());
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
package vn.bluemoon.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import vn.bluemoon.model.NhanKhauChuaCoTaiKhoanDTO;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.service.AuthService;
import vn.bluemoon.service.TaiKhoanService;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Điều khiển màn hình Quản lý Tài khoản (ADMIN - FT-11) và Đổi mật khẩu (FT-09 RBAC).
 */
public class TaiKhoanController {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();
    private final AuthService authService = new AuthService();
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TabPane tabPaneTaiKhoan;
    @FXML private Tab tabQuanLyTaiKhoan;
    @FXML private Tab tabDoiMatKhau;

    // --- Tab Quản lý tài khoản (ADMIN) ---
    @FXML private TextField txtTimKiem;
    @FXML private ComboBox<String> cbLocVaiTro;
    @FXML private ComboBox<String> cbLocTrangThai;

    @FXML private TableView<TaiKhoan> tblTaiKhoan;
    @FXML private TableColumn<TaiKhoan, String> colMaTK;
    @FXML private TableColumn<TaiKhoan, String> colTenDangNhap;
    @FXML private TableColumn<TaiKhoan, String> colHoTen;
    @FXML private TableColumn<TaiKhoan, String> colSoDienThoai;
    @FXML private TableColumn<TaiKhoan, String> colVaiTro;
    @FXML private TableColumn<TaiKhoan, String> colPhong;
    @FXML private TableColumn<TaiKhoan, String> colTrangThai;
    @FXML private TableColumn<TaiKhoan, String> colNgayTao;

    @FXML private Label lblSelectedAccount;
    @FXML private TextField txtTenDangNhap;
    @FXML private PasswordField txtMatKhau;
    @FXML private TextField txtHoTen;
    @FXML private TextField txtSoDienThoai;
    @FXML private ComboBox<String> cbVaiTro;
    @FXML private VBox boxNhanKhauLink;
    @FXML private ComboBox<NhanKhauChuaCoTaiKhoanDTO> cbNhanKhauChuaTK;

    @FXML private Button btnCapTaiKhoan;
    @FXML private Button btnCapNhat;
    @FXML private Button btnKhoaMoKhoa;
    @FXML private Button btnDatLaiMatKhau;
    @FXML private Button btnGanNhanKhau;

    // --- Tab Đổi mật khẩu ---
    @FXML private Label lblCurrentUser;
    @FXML private Label lblCurrentRole;
    @FXML private Label lblCurrentRoom;
    @FXML private PasswordField txtMatKhauCu;
    @FXML private PasswordField txtMatKhauMoi;
    @FXML private PasswordField txtXacNhanMatKhauMoi;
    @FXML private Label lblChangePassMessage;

    private TaiKhoan selectedTaiKhoan;

    @FXML
    public void initialize() {
        UserSession session = UserSession.getInstance();
        hienThiThongTinCaNhan(session);

        // RBAC FT-09: Chỉ ADMIN mới được mở tab Quản lý tài khoản
        if (!session.isAdmin()) {
            tabPaneTaiKhoan.getTabs().remove(tabQuanLyTaiKhoan);
            return;
        }

        cauHinhBoLoc();
        cauHinhBang();
        cauHinhForm();

        loadDanhSachTaiKhoan();
        loadNhanKhauChuaCoTaiKhoan();
    }

    private void hienThiThongTinCaNhan(UserSession session) {
        if (!session.isLoggedIn()) {
            lblCurrentUser.setText("Chưa đăng nhập");
            return;
        }
        lblCurrentUser.setText("Tài khoản: " + session.getHoTen() + " (@" + session.getTenDangNhap() + ")");
        lblCurrentRole.setText("Vai trò: " + session.getVaiTro());
        lblCurrentRoom.setText("Phòng liên kết: "
                + (session.getMaPhong() != null ? session.getMaPhong() : "Không áp dụng / Chưa gán"));
    }

    private void cauHinhBoLoc() {
        cbLocVaiTro.setItems(FXCollections.observableArrayList("Tất cả", "ADMIN", "NHAN_VIEN", "CU_DAN"));
        cbLocVaiTro.getSelectionModel().selectFirst();

        cbLocTrangThai.setItems(FXCollections.observableArrayList("Tất cả", "Hoạt động", "Đã khóa"));
        cbLocTrangThai.getSelectionModel().selectFirst();
    }

    private void cauHinhBang() {
        colMaTK.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMaTK())));
        colTenDangNhap.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTenDangNhap()));
        colHoTen.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getHoTen()));
        colSoDienThoai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSoDienThoai() != null ? d.getValue().getSoDienThoai() : "-"));
        colVaiTro.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVaiTro()));
        colPhong.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMaPhong() != null ? d.getValue().getMaPhong() : "-"));
        colTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isTrangThai() ? "Hoạt động" : "Đã khóa"));
        colNgayTao.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getNgayTao() != null ? d.getValue().getNgayTao().format(DT_FMT) : ""));

        tblTaiKhoan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, tk) -> {
            if (tk != null) {
                chonTaiKhoan(tk);
            }
        });
    }

    private void cauHinhForm() {
        cbVaiTro.setItems(FXCollections.observableArrayList("CU_DAN", "NHAN_VIEN", "ADMIN"));
        cbVaiTro.getSelectionModel().select("CU_DAN");
        cbVaiTro.valueProperty().addListener((obs, oldVal, newVal) -> updateNhanKhauBoxVisibility(newVal));
        updateNhanKhauBoxVisibility(cbVaiTro.getValue());
        updateActionButtonStates(false);
    }

    private void updateNhanKhauBoxVisibility(String vaiTro) {
        boolean isCuDan = RoleGuard.ROLE_CU_DAN.equalsIgnoreCase(vaiTro);
        boxNhanKhauLink.setDisable(!isCuDan);
    }

    private void chonTaiKhoan(TaiKhoan tk) {
        this.selectedTaiKhoan = tk;
        lblSelectedAccount.setText("Đang chọn: #" + tk.getMaTK() + " - " + tk.getTenDangNhap()
                + (tk.isTrangThai() ? " (Hoạt động)" : " (Đã khóa)"));
        txtTenDangNhap.setText(tk.getTenDangNhap());
        txtTenDangNhap.setDisable(true);
        txtMatKhau.clear();
        txtHoTen.setText(tk.getHoTen());
        txtSoDienThoai.setText(tk.getSoDienThoai() != null ? tk.getSoDienThoai() : "");
        cbVaiTro.setValue(tk.getVaiTro());
        btnKhoaMoKhoa.setText(tk.isTrangThai() ? "Khóa tài khoản" : "Mở khóa TK");
        updateActionButtonStates(true);
    }

    private void updateActionButtonStates(boolean hasSelection) {
        btnCapNhat.setDisable(!hasSelection);
        btnKhoaMoKhoa.setDisable(!hasSelection);
        btnDatLaiMatKhau.setDisable(!hasSelection);
        btnGanNhanKhau.setDisable(!hasSelection);
    }

    @FXML
    private void handleTimKiem() {
        loadDanhSachTaiKhoan();
    }

    @FXML
    private void handleLamMoiBang() {
        txtTimKiem.clear();
        cbLocVaiTro.getSelectionModel().selectFirst();
        cbLocTrangThai.getSelectionModel().selectFirst();
        loadDanhSachTaiKhoan();
        loadNhanKhauChuaCoTaiKhoan();
    }

    @FXML
    private void handleXoaForm() {
        selectedTaiKhoan = null;
        tblTaiKhoan.getSelectionModel().clearSelection();
        lblSelectedAccount.setText("Chế độ: Tạo tài khoản mới");
        txtTenDangNhap.clear();
        txtTenDangNhap.setDisable(false);
        txtMatKhau.clear();
        txtHoTen.clear();
        txtSoDienThoai.clear();
        cbVaiTro.setValue("CU_DAN");
        cbNhanKhauChuaTK.getSelectionModel().clearSelection();
        btnKhoaMoKhoa.setText("Khóa / Mở khóa");
        updateActionButtonStates(false);
    }

    @FXML
    private void handleCapTaiKhoan() {
        try {
            NhanKhauChuaCoTaiKhoanDTO selectedNK = cbNhanKhauChuaTK.getValue();
            Integer maNK = selectedNK != null ? selectedNK.getMaNhanKhau() : null;
            int maTK = taiKhoanService.capTaiKhoan(
                    txtTenDangNhap.getText(),
                    txtMatKhau.getText(),
                    txtHoTen.getText(),
                    txtSoDienThoai.getText(),
                    cbVaiTro.getValue(),
                    maNK
            );
            showInfo("Đã cấp tài khoản #" + maTK + " thành công!");
            handleXoaForm();
            loadDanhSachTaiKhoan();
            loadNhanKhauChuaCoTaiKhoan();
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleCapNhatTaiKhoan() {
        if (selectedTaiKhoan == null) {
            showError("Vui lòng chọn một tài khoản trong bảng.");
            return;
        }
        try {
            taiKhoanService.capNhatTaiKhoan(
                    selectedTaiKhoan.getMaTK(),
                    txtHoTen.getText(),
                    txtSoDienThoai.getText(),
                    cbVaiTro.getValue()
            );
            showInfo("Đã cập nhật thông tin tài khoản @" + selectedTaiKhoan.getTenDangNhap());
            loadDanhSachTaiKhoan();
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleKhoaMoKhoa() {
        if (selectedTaiKhoan == null) {
            showError("Vui lòng chọn một tài khoản trong bảng.");
            return;
        }
        boolean trangThaiMoi = !selectedTaiKhoan.isTrangThai();
        String actionText = trangThaiMoi ? "mở khóa" : "khóa";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận " + actionText + " tài khoản");
        confirm.setHeaderText(null);
        confirm.setContentText("Bạn chắc chắn muốn " + actionText + " tài khoản @" + selectedTaiKhoan.getTenDangNhap() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            taiKhoanService.doiTrangThaiKhoa(selectedTaiKhoan.getMaTK(), trangThaiMoi);
            showInfo("Đã " + actionText + " tài khoản @" + selectedTaiKhoan.getTenDangNhap());
            handleXoaForm();
            loadDanhSachTaiKhoan();
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleDatLaiMatKhau() {
        if (selectedTaiKhoan == null) {
            showError("Vui lòng chọn một tài khoản trong bảng.");
            return;
        }
        try {
            taiKhoanService.datLaiMatKhau(selectedTaiKhoan.getMaTK(), txtMatKhau.getText());
            txtMatKhau.clear();
            showInfo("Đã đặt lại mật khẩu (mã hóa BCrypt) cho tài khoản @" + selectedTaiKhoan.getTenDangNhap());
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleGanNhanKhau() {
        if (selectedTaiKhoan == null) {
            showError("Vui lòng chọn một tài khoản CU_DAN trong bảng.");
            return;
        }
        NhanKhauChuaCoTaiKhoanDTO selectedNK = cbNhanKhauChuaTK.getValue();
        if (selectedNK == null) {
            showError("Vui lòng chọn một cư dân chưa có tài khoản ở danh sách thả xuống.");
            return;
        }
        try {
            taiKhoanService.ganNhanKhauChoTaiKhoan(selectedTaiKhoan.getMaTK(), selectedNK.getMaNhanKhau());
            showInfo("Đã gán cư dân " + selectedNK.getHoTen() + " (Phòng " + selectedNK.getMaPhong()
                    + ") cho tài khoản @" + selectedTaiKhoan.getTenDangNhap());
            loadDanhSachTaiKhoan();
            loadNhanKhauChuaCoTaiKhoan();
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleDoiMatKhau() {
        lblChangePassMessage.setVisible(false);
        lblChangePassMessage.setManaged(false);
        try {
            int maTK = UserSession.getInstance().getMaTK();
            authService.changePassword(
                    maTK,
                    txtMatKhauCu.getText(),
                    txtMatKhauMoi.getText(),
                    txtXacNhanMatKhauMoi.getText()
            );
            txtMatKhauCu.clear();
            txtMatKhauMoi.clear();
            txtXacNhanMatKhauMoi.clear();
            lblChangePassMessage.setText("Đổi mật khẩu thành công! Mật khẩu mới đã được mã hóa BCrypt.");
            lblChangePassMessage.getStyleClass().setAll("success-banner");
            lblChangePassMessage.setVisible(true);
            lblChangePassMessage.setManaged(true);
        } catch (IllegalArgumentException | SecurityException e) {
            lblChangePassMessage.setText(e.getMessage());
            lblChangePassMessage.getStyleClass().setAll("error-banner");
            lblChangePassMessage.setVisible(true);
            lblChangePassMessage.setManaged(true);
        } catch (SQLException e) {
            lblChangePassMessage.setText("Lỗi cơ sở dữ liệu: " + e.getMessage());
            lblChangePassMessage.getStyleClass().setAll("error-banner");
            lblChangePassMessage.setVisible(true);
            lblChangePassMessage.setManaged(true);
        }
    }

    private void loadDanhSachTaiKhoan() {
        try {
            String roleVal = cbLocVaiTro.getValue();
            String roleFilter = (roleVal == null || "Tất cả".equals(roleVal)) ? "ALL" : roleVal;

            String statusVal = cbLocTrangThai.getValue();
            Boolean statusFilter = null;
            if ("Hoạt động".equals(statusVal)) {
                statusFilter = Boolean.TRUE;
            } else if ("Đã khóa".equals(statusVal)) {
                statusFilter = Boolean.FALSE;
            }

            List<TaiKhoan> list = taiKhoanService.layDanhSachTaiKhoan(txtTimKiem.getText(), roleFilter, statusFilter);
            tblTaiKhoan.setItems(FXCollections.observableArrayList(list));
        } catch (SecurityException | SQLException e) {
            showError("Không thể tải danh sách tài khoản: " + e.getMessage());
        }
    }

    private void loadNhanKhauChuaCoTaiKhoan() {
        try {
            List<NhanKhauChuaCoTaiKhoanDTO> list = taiKhoanService.layDanhSachNhanKhauChuaCoTaiKhoan();
            cbNhanKhauChuaTK.setItems(FXCollections.observableArrayList(list));
        } catch (SecurityException | SQLException e) {
            showError("Không thể tải danh sách cư dân chưa có tài khoản: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Thông báo lỗi");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

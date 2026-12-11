package vn.bluemoon.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import vn.bluemoon.service.AuthService;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.io.IOException;
import java.net.URL;

public class MainController {

    private final AuthService authService = new AuthService();

    @FXML private BorderPane mainBorderPane;
    @FXML private VBox sidebarMenu;
    @FXML private Label lblPageTitle;
    @FXML private Label lblUserInfo;

    @FXML private Button btnTongQuan;
    @FXML private Button btnPhong;
    @FXML private Button btnCuDan;
    @FXML private Button btnKhoanThu;
    @FXML private Button btnThuTien;
    @FXML private Button btnCongCuDan;
    @FXML private Button btnTaiKhoan;

    @FXML
    public void initialize() {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn()) {
            lblUserInfo.setText("Chưa đăng nhập");
            applyRoleVisibility(null);
            showAccessDenied("Vui lòng đăng nhập để sử dụng hệ thống.");
            return;
        }

        String roomInfo = session.getMaPhong() != null ? "\nPhòng: " + session.getMaPhong() : "";
        lblUserInfo.setText("Tài khoản: " + session.getHoTen()
                + "\nVai trò: " + session.getVaiTro()
                + roomInfo);

        applyRoleVisibility(session);

        if (session.isCuDan()) {
            handleShowCongCuDan();
        } else {
            handleShowTongQuan();
        }
    }

    private void applyRoleVisibility(UserSession session) {
        if (session == null || !session.isLoggedIn()) {
            hideButton(btnTongQuan);
            hideButton(btnPhong);
            hideButton(btnCuDan);
            hideButton(btnKhoanThu);
            hideButton(btnThuTien);
            hideButton(btnCongCuDan);
            hideButton(btnTaiKhoan);
            return;
        }

        if (session.isCuDan()) {
            // FT-09: Cư dân không được vào các trang quản trị
            hideButton(btnTongQuan);
            hideButton(btnPhong);
            hideButton(btnCuDan);
            hideButton(btnKhoanThu);
            hideButton(btnThuTien);
            showButton(btnCongCuDan);
            showButton(btnTaiKhoan);
            btnTaiKhoan.setText("🔐  Đổi mật khẩu");
        } else if (session.isNhanVien()) {
            showButton(btnTongQuan);
            showButton(btnPhong);
            showButton(btnCuDan);
            showButton(btnKhoanThu);
            showButton(btnThuTien);
            hideButton(btnCongCuDan);
            showButton(btnTaiKhoan);
            btnTaiKhoan.setText("🔐  Đổi mật khẩu");
        } else {
            // ADMIN
            showButton(btnTongQuan);
            showButton(btnPhong);
            showButton(btnCuDan);
            showButton(btnKhoanThu);
            showButton(btnThuTien);
            hideButton(btnCongCuDan);
            showButton(btnTaiKhoan);
            btnTaiKhoan.setText("🔐  Quản lý Tài khoản");
        }
    }

    private void hideButton(Button btn) {
        btn.setVisible(false);
        btn.setManaged(false);
    }

    private void showButton(Button btn) {
        btn.setVisible(true);
        btn.setManaged(true);
    }

    @FXML
    private void handleToggleSidebar() {
        boolean visible = !sidebarMenu.isVisible();
        sidebarMenu.setVisible(visible);
        sidebarMenu.setManaged(visible);
    }

    @FXML
    private void handleShowTongQuan() {
        if (!checkAccess(RoleGuard.Module.TONG_QUAN)) {
            return;
        }
        setActiveButton(btnTongQuan);
        lblPageTitle.setText("TỔNG QUAN HỆ THỐNG");
        loadView("/fxml/TongQuanView.fxml",
                "Màn hình Tổng quan",
                "Không tìm thấy resources/fxml/TongQuanView.fxml.");
    }

    @FXML
    private void handleShowPhong() {
        if (!checkAccess(RoleGuard.Module.PHONG)) {
            return;
        }
        setActiveButton(btnPhong);
        lblPageTitle.setText("QUẢN LÝ PHÒNG & SƠ ĐỒ TẦNG");
        loadView("/fxml/PhongView.fxml",
                "Module Phòng & Sơ đồ (Dev 1 - Thành viên 2)",
                "Tạo file resources/fxml/PhongView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowCuDan() {
        if (!checkAccess(RoleGuard.Module.CU_DAN)) {
            return;
        }
        setActiveButton(btnCuDan);
        lblPageTitle.setText("QUẢN LÝ HỘ KHẨU & CƯ DÂN");
        loadView("/fxml/CuDanView.fxml",
                "Module Hộ khẩu & Cư dân (Dev 1 - Thành viên 2)",
                "Tạo file resources/fxml/CuDanView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowKhoanThu() {
        if (!checkAccess(RoleGuard.Module.KHOAN_THU)) {
            return;
        }
        setActiveButton(btnKhoanThu);
        lblPageTitle.setText("DANH MỤC KHOẢN THU & CHỈ SỐ ĐIỆN NƯỚC");
        loadView("/fxml/KhoanThuView.fxml",
                "Module Khoản thu & Điện nước (Dev 2 - Thành viên 3)",
                "Tạo file resources/fxml/KhoanThuView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowThuTien() {
        if (!checkAccess(RoleGuard.Module.THU_TIEN)) {
            return;
        }
        setActiveButton(btnThuTien);
        lblPageTitle.setText("THU TIỀN & BÁO CÁO DOANH THU");
        loadView("/fxml/ThuTienView.fxml",
                "Module Thu tiền & Báo cáo (Dev 3 - Thành viên 4)",
                "Tạo file resources/fxml/ThuTienView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowCongCuDan() {
        if (!checkAccess(RoleGuard.Module.CONG_CU_DAN)) {
            return;
        }
        setActiveButton(btnCongCuDan);
        lblPageTitle.setText("CỔNG CƯ DÂN - TRA CỨU HÓA ĐƠN");
        loadView("/fxml/CongCuDanView.fxml",
                "Cổng cư dân (Dev 4 - Thành viên 5)",
                "Không tìm thấy resources/fxml/CongCuDanView.fxml.");
    }

    @FXML
    private void handleShowTaiKhoan() {
        if (!checkAccess(RoleGuard.Module.DOI_MAT_KHAU)) {
            return;
        }
        setActiveButton(btnTaiKhoan);
        UserSession session = UserSession.getInstance();
        lblPageTitle.setText(session.isAdmin() ? "QUẢN LÝ TÀI KHOẢN & BẢO MẬT" : "THÔNG TIN & ĐỔI MẬT KHẨU");
        loadView("/fxml/TaiKhoanView.fxml",
                "Module Tài khoản & Bảo mật (Dev 4 - Thành viên 5)",
                "Không tìm thấy resources/fxml/TaiKhoanView.fxml.");
    }

    @FXML
    private void handleDangXuat() {
        authService.logout();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 920, 620);
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.setTitle("BlueMoon - Đăng nhập hệ thống");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setHeaderText(null);
            alert.setContentText("Không thể quay về màn hình đăng nhập: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private boolean checkAccess(RoleGuard.Module module) {
        try {
            RoleGuard.requireModuleAccess(UserSession.getInstance(), module);
            return true;
        } catch (SecurityException ex) {
            lblPageTitle.setText("TRUY CẬP BỊ TỪ CHỐI (RBAC)");
            showAccessDenied(ex.getMessage());
            return false;
        }
    }

    private void showAccessDenied(String message) {
        VBox box = new VBox(10);
        box.setStyle("-fx-alignment: center; -fx-background-color: #FEF2F2; -fx-padding: 40;");
        Label lblTitle = new Label("⛔ Không có quyền truy cập");
        lblTitle.setFont(Font.font("System Bold", 18));
        lblTitle.setStyle("-fx-text-fill: #B91C1C;");
        Label lblDesc = new Label(message);
        lblDesc.setFont(Font.font(14));
        lblDesc.setStyle("-fx-text-fill: #7F1D1D;");
        lblDesc.setWrapText(true);
        box.getChildren().addAll(lblTitle, lblDesc);
        mainBorderPane.setCenter(box);
    }

    private void loadView(String fxmlPath, String fallbackTitle, String fallbackDesc) {
        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            showPlaceholder(fallbackTitle, fallbackDesc);
            return;
        }
        try {
            Node view = FXMLLoader.load(resource);
            mainBorderPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            showPlaceholder("Lỗi tải giao diện: " + fxmlPath, e.getMessage());
        }
    }

    private void showPlaceholder(String title, String description) {
        VBox box = new VBox(10);
        box.setStyle("-fx-alignment: center; -fx-background-color: #F8FAFC; -fx-padding: 40;");
        Label lblTitle = new Label(title);
        lblTitle.setFont(Font.font("System Bold", 18));
        lblTitle.setStyle("-fx-text-fill: #1E293B;");
        Label lblDesc = new Label(description);
        lblDesc.setFont(Font.font(14));
        lblDesc.setStyle("-fx-text-fill: #64748B;");
        box.getChildren().addAll(lblTitle, lblDesc);
        mainBorderPane.setCenter(box);
    }

    private void setActiveButton(Button activeBtn) {
        Button[] buttons = {btnTongQuan, btnPhong, btnCuDan, btnKhoanThu, btnThuTien, btnCongCuDan, btnTaiKhoan};
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-padding: 10 14; -fx-cursor: hand;";
        String activeStyle = "-fx-background-color: #334155; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 14; -fx-cursor: hand;";

        for (Button btn : buttons) {
            btn.setStyle(btn == activeBtn ? activeStyle : defaultStyle);
        }
    }
}

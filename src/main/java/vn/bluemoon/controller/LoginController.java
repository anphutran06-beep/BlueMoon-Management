package vn.bluemoon.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import vn.bluemoon.model.TaiKhoan;
import vn.bluemoon.service.AuthService;
import vn.bluemoon.util.UserSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Điều khiển màn hình Đăng nhập và Đăng ký tài khoản Cư dân (FT-11).
 */
public class LoginController {

    private final AuthService authService = new AuthService();

    @FXML private Button btnTabLogin;
    @FXML private Button btnTabRegister;
    @FXML private VBox boxLoginForm;
    @FXML private ScrollPane scrollRegisterForm;

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblLoginMessage;

    @FXML private TextField txtRegUsername;
    @FXML private PasswordField txtRegPassword;
    @FXML private PasswordField txtRegConfirmPassword;
    @FXML private TextField txtRegHoTen;
    @FXML private TextField txtRegMaPhong;
    @FXML private TextField txtRegCccdHoacSdt;
    @FXML private TextField txtRegSoDienThoai;
    @FXML private Label lblRegisterMessage;

    @FXML
    public void initialize() {
        UserSession.getInstance().clearSession();
    }

    @FXML
    private void handleSwitchToLogin() {
        boxLoginForm.setVisible(true);
        boxLoginForm.setManaged(true);
        scrollRegisterForm.setVisible(false);
        scrollRegisterForm.setManaged(false);
        btnTabLogin.getStyleClass().setAll("mobile-segment-btn-active");
        btnTabRegister.getStyleClass().setAll("mobile-segment-btn");
        hideMessage(lblRegisterMessage);
    }

    @FXML
    private void handleSwitchToRegister() {
        boxLoginForm.setVisible(false);
        boxLoginForm.setManaged(false);
        scrollRegisterForm.setVisible(true);
        scrollRegisterForm.setManaged(true);
        btnTabLogin.getStyleClass().setAll("mobile-segment-btn");
        btnTabRegister.getStyleClass().setAll("mobile-segment-btn-active");
        hideMessage(lblLoginMessage);
    }

    @FXML
    private void handleLogin() {
        hideMessage(lblLoginMessage);
        try {
            TaiKhoan tk = authService.login(txtUsername.getText(), txtPassword.getText());
            openMainWindow(tk);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(lblLoginMessage, e.getMessage());
        } catch (SQLException e) {
            showError(lblLoginMessage, "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
        } catch (IOException e) {
            showError(lblLoginMessage, "Không thể mở màn hình chính: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        hideMessage(lblRegisterMessage);
        try {
            TaiKhoan created = authService.registerResident(
                    txtRegUsername.getText(),
                    txtRegPassword.getText(),
                    txtRegConfirmPassword.getText(),
                    txtRegHoTen.getText(),
                    txtRegSoDienThoai.getText(),
                    txtRegMaPhong.getText(),
                    txtRegCccdHoacSdt.getText()
            );
            String registeredUser = created.getTenDangNhap();
            clearRegisterForm();
            handleSwitchToLogin();
            txtUsername.setText(registeredUser);
            txtPassword.clear();
            showSuccess(lblLoginMessage, "Đăng ký thành công cho phòng " + created.getMaPhong()
                    + ". Vui lòng đăng nhập bằng tài khoản vừa tạo.");
        } catch (IllegalArgumentException e) {
            showError(lblRegisterMessage, e.getMessage());
        } catch (SQLException e) {
            showError(lblRegisterMessage, "Lỗi cơ sở dữ liệu khi đăng ký: " + e.getMessage());
        }
    }

    private void openMainWindow(TaiKhoan tk) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainLayout.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 720);
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.setTitle("BlueMoon - Hệ thống Quản lý Chung cư (" + tk.getVaiTro() + ")");
        stage.setMinWidth(380);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private void clearRegisterForm() {
        txtRegUsername.clear();
        txtRegPassword.clear();
        txtRegConfirmPassword.clear();
        txtRegHoTen.clear();
        txtRegMaPhong.clear();
        txtRegCccdHoacSdt.clear();
        txtRegSoDienThoai.clear();
    }

    private void showError(Label target, String message) {
        target.setText(message);
        target.getStyleClass().setAll("error-banner");
        target.setVisible(true);
        target.setManaged(true);
    }

    private void showSuccess(Label target, String message) {
        target.setText(message);
        target.getStyleClass().setAll("success-banner");
        target.setVisible(true);
        target.setManaged(true);
    }

    private void hideMessage(Label target) {
        target.setVisible(false);
        target.setManaged(false);
    }
}

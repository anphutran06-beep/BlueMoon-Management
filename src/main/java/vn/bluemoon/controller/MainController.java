package vn.bluemoon.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import vn.bluemoon.util.UserSession;

import java.io.IOException;
import java.net.URL;

public class MainController {

    @FXML private BorderPane mainBorderPane;
    @FXML private Label lblPageTitle;
    @FXML private Label lblUserInfo;

    @FXML private Button btnTongQuan;
    @FXML private Button btnPhong;
    @FXML private Button btnCuDan;
    @FXML private Button btnKhoanThu;
    @FXML private Button btnThuTien;
    @FXML private Button btnTaiKhoan;

    @FXML
    public void initialize() {
        UserSession session = UserSession.getInstance();
        lblUserInfo.setText("Tài khoản: " + session.getHoTen() + "\nVai trò: " + session.getVaiTro());

        if (session.isCuDan()) {
            btnPhong.setVisible(false);
            btnPhong.setManaged(false);
            btnCuDan.setVisible(false);
            btnCuDan.setManaged(false);
            btnKhoanThu.setVisible(false);
            btnKhoanThu.setManaged(false);
            btnThuTien.setVisible(false);
            btnThuTien.setManaged(false);
        }
    }

    @FXML
    private void handleShowTongQuan() {
        setActiveButton(btnTongQuan);
        lblPageTitle.setText("TỔNG QUAN HỆ THỐNG");
        showPlaceholder("Màn hình Tổng quan", "Dashboard thống kê nhanh tình hình chung cư BlueMoon.");
    }

    @FXML
    private void handleShowPhong() {
        setActiveButton(btnPhong);
        lblPageTitle.setText("QUẢN LÝ PHÒNG & SƠ ĐỒ TẦNG");
        loadView("/fxml/PhongView.fxml",
                "Module Phòng & Sơ đồ (Dev 1 - Thành viên 2)",
                "Tạo file resources/fxml/PhongView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowCuDan() {
        setActiveButton(btnCuDan);
        lblPageTitle.setText("QUẢN LÝ HỘ KHẨU & CƯ DÂN");
        loadView("/fxml/CuDanView.fxml",
                "Module Hộ khẩu & Cư dân (Dev 1 - Thành viên 2)",
                "Tạo file resources/fxml/CuDanView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowKhoanThu() {
        setActiveButton(btnKhoanThu);
        lblPageTitle.setText("DANH MỤC KHOẢN THU & CHỈ SỐ ĐIỆN NƯỚC");
        loadView("/fxml/KhoanThuView.fxml",
                "Module Khoản thu & Điện nước (Dev 2 - Thành viên 3)",
                "Tạo file resources/fxml/KhoanThuView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowThuTien() {
        setActiveButton(btnThuTien);
        lblPageTitle.setText("THU TIỀN & BÁO CÁO DOANH THU");
        loadView("/fxml/ThuTienView.fxml",
                "Module Thu tiền & Báo cáo (Dev 3 - Thành viên 4)",
                "Tạo file resources/fxml/ThuTienView.fxml để hiển thị giao diện tại đây.");
    }

    @FXML
    private void handleShowTaiKhoan() {
        setActiveButton(btnTaiKhoan);
        lblPageTitle.setText("QUẢN LÝ TÀI KHOẢN & CỔNG CƯ DÂN");
        loadView("/fxml/TaiKhoanView.fxml",
                "Module Tài khoản & Cổng cư dân (Dev 4 - Thành viên 5)",
                "Tạo file resources/fxml/TaiKhoanView.fxml để hiển thị giao diện tại đây.");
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
        Button[] buttons = {btnTongQuan, btnPhong, btnCuDan, btnKhoanThu, btnThuTien, btnTaiKhoan};
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-padding: 10 14; -fx-cursor: hand;";
        String activeStyle = "-fx-background-color: #334155; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 14; -fx-cursor: hand;";

        for (Button btn : buttons) {
            btn.setStyle(btn == activeBtn ? activeStyle : defaultStyle);
        }
    }
}
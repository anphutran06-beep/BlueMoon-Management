package vn.bluemoon.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import vn.bluemoon.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TongQuanController {

    @FXML private Label lblThoiGianCapNhat;
    @FXML private Label lblSoPhong;
    @FXML private Label lblChiTietPhong;
    @FXML private Label lblSoCuDan;
    @FXML private Label lblSoHo;
    @FXML private Label lblTongDaThu;
    @FXML private Label lblHoaDonNo;
    @FXML private Label lblTongTienNo;

    @FXML private TableView<HoaDonRow> tblHoaDonCanThu;
    @FXML private TableColumn<HoaDonRow, String> colMaHD;
    @FXML private TableColumn<HoaDonRow, String> colPhong;
    @FXML private TableColumn<HoaDonRow, String> colChuHo;
    @FXML private TableColumn<HoaDonRow, String> colKy;
    @FXML private TableColumn<HoaDonRow, String> colTongTien;
    @FXML private TableColumn<HoaDonRow, String> colHanChot;
    @FXML private TableColumn<HoaDonRow, String> colTrangThai;

    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    @FXML
    public void initialize() {
        colMaHD.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().maHD));
        colPhong.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().phong));
        colChuHo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().chuHo));
        colKy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().ky));
        colTongTien.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tongTien));
        colHanChot.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().hanChot));
        colTrangThai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().trangThai));

        loadDashboardData();
    }

    @FXML
    private void handleLamMoi() {
        loadDashboardData();
    }

    private void loadDashboardData() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            // 1. Thống kê phòng
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS Tong, " +
                            "SUM(CASE WHEN TrangThai = N'Đang sử dụng' THEN 1 ELSE 0 END) AS DangO, " +
                            "SUM(CASE WHEN TrangThai = N'Còn trống' THEN 1 ELSE 0 END) AS ConTrong " +
                            "FROM Phong");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int tong = rs.getInt("Tong");
                    int dangO = rs.getInt("DangO");
                    int conTrong = rs.getInt("ConTrong");
                    lblSoPhong.setText(dangO + " / " + tong + " phòng");
                    lblChiTietPhong.setText("Đang ở: " + dangO + " | Còn trống: " + conTrong);
                }
            }

            // 2. Thống kê hộ gia đình & nhân khẩu
            int soHo = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM HoGiaDinh WHERE TrangThaiHo = N'Đang ở'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    soHo = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM NhanKhau nk JOIN HoGiaDinh h ON nk.MaHo = h.MaHo WHERE h.TrangThaiHo = N'Đang ở'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblSoCuDan.setText(rs.getInt(1) + " cư dân");
                    lblSoHo.setText("Thuộc " + soHo + " hộ gia đình đang ở");
                }
            }

            // 3. Tổng doanh thu đã thu
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ISNULL(SUM(SoTien), 0) FROM ThanhToan WHERE TrangThai = N'Thành công'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblTongDaThu.setText(formatVND(rs.getDouble(1)));
                }
            }

            // 4. Hóa đơn chưa hoàn tất & danh sách chi tiết
            ObservableList<HoaDonRow> list = FXCollections.observableArrayList();
            double tongNo = 0;
            String sqlHoaDon =
                    "SELECT hd.MaHD, h.MaPhong, ISNULL(nk.HoTen, N'Chưa cập nhật') AS ChuHo, " +
                            "hd.Thang, hd.Nam, hd.TongTien, CONVERT(VARCHAR(10), hd.HanChot, 103) AS HanChot, hd.TrangThai " +
                            "FROM HoaDon hd " +
                            "JOIN HoGiaDinh h ON hd.MaHo = h.MaHo " +
                            "LEFT JOIN NhanKhau nk ON h.MaHo = nk.MaHo AND nk.LaChuHo = 1 " +
                            "WHERE hd.TrangThai IN (N'Chưa thanh toán', N'Thanh toán một phần', N'Quá hạn') " +
                            "ORDER BY hd.Nam DESC, hd.Thang DESC, hd.MaHD ASC";

            try (PreparedStatement ps = conn.prepareStatement(sqlHoaDon);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double tien = rs.getDouble("TongTien");
                    tongNo += tien;
                    list.add(new HoaDonRow(
                            "#" + rs.getInt("MaHD"),
                            rs.getString("MaPhong"),
                            rs.getString("ChuHo"),
                            rs.getInt("Thang") + "/" + rs.getInt("Nam"),
                            formatVND(tien),
                            rs.getString("HanChot"),
                            rs.getString("TrangThai")
                    ));
                }
            }

            tblHoaDonCanThu.setItems(list);
            lblHoaDonNo.setText(list.size() + " hóa đơn");
            lblTongTienNo.setText("Tổng giá trị: " + formatVND(tongNo));
            lblThoiGianCapNhat.setText("Cập nhật lúc: " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy")));

        } catch (Exception e) {
            e.printStackTrace();
            lblThoiGianCapNhat.setText("Lỗi tải thống kê: " + e.getMessage());
        }
    }

    private String formatVND(double amount) {
        return currencyFormat.format(Math.round(amount)) + " đ";
    }

    public static class HoaDonRow {
        final String maHD;
        final String phong;
        final String chuHo;
        final String ky;
        final String tongTien;
        final String hanChot;
        final String trangThai;

        public HoaDonRow(String maHD, String phong, String chuHo, String ky, String tongTien, String hanChot, String trangThai) {
            this.maHD = maHD;
            this.phong = phong;
            this.chuHo = chuHo;
            this.ky = ky;
            this.tongTien = tongTien;
            this.hanChot = hanChot;
            this.trangThai = trangThai;
        }
    }
}
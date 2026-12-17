package vn.bluemoon.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import vn.bluemoon.model.Phong;
import vn.bluemoon.repository.PhongRepository;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class SoDoTangController {

    @FXML
    private ComboBox<String> cbFilterTang;

    @FXML
    private ComboBox<String> cbFilterTrangThai;

    @FXML
    private Label lblTongQuan;

    @FXML
    private VBox containerTang;

    private final PhongRepository phongRepository = new PhongRepository();
    private List<Phong> allRooms = List.of();

    @FXML
    public void initialize() {
        cbFilterTrangThai.getItems().setAll(
                "Tất cả trạng thái",
                "Đang sử dụng",
                "Còn trống",
                "Bảo trì"
        );
        cbFilterTrangThai.getSelectionModel().selectFirst();

        cbFilterTang.setOnAction(e -> handleFilter());
        cbFilterTrangThai.setOnAction(e -> handleFilter());

        handleRefresh();
    }

    @FXML
    private void handleRefresh() {
        try {
            allRooms = phongRepository.findAll();
        } catch (SQLException e) {
            allRooms = List.of();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi tải dữ liệu");
            alert.setHeaderText("Không thể tải danh sách phòng cho sơ đồ tầng");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }

        List<Integer> tangList = allRooms.stream()
                .map(Phong::getTang)
                .distinct()
                .sorted()
                .toList();

        String currentTang = cbFilterTang.getValue();
        cbFilterTang.getItems().clear();
        cbFilterTang.getItems().add("Tất cả tầng");
        for (Integer tang : tangList) {
            cbFilterTang.getItems().add("Tầng " + tang);
        }

        if (currentTang != null && cbFilterTang.getItems().contains(currentTang)) {
            cbFilterTang.setValue(currentTang);
        } else {
            cbFilterTang.getSelectionModel().selectFirst();
        }

        handleFilter();
    }

    @FXML
    private void handleFilter() {
        String selectedTang = cbFilterTang.getValue();
        String selectedTrangThai = cbFilterTrangThai.getValue();

        List<Phong> filtered = allRooms.stream()
                .filter(p -> selectedTang == null
                        || selectedTang.equals("Tất cả tầng")
                        || ("Tầng " + p.getTang()).equals(selectedTang))
                .filter(p -> {
                    if (selectedTrangThai == null || selectedTrangThai.equals("Tất cả trạng thái")) {
                        return true;
                    }
                    String roomStatus = nullToEmpty(p.getTrangThai()).toLowerCase();
                    if ("Đang sử dụng".equalsIgnoreCase(selectedTrangThai)) {
                        return roomStatus.contains("đang sử dụng") || roomStatus.contains("đang ở");
                    }
                    if ("Còn trống".equalsIgnoreCase(selectedTrangThai)) {
                        return roomStatus.contains("trống");
                    }
                    return selectedTrangThai.equalsIgnoreCase(nullToEmpty(p.getTrangThai()));
                })
                .toList();

        lblTongQuan.setText("Hiển thị: " + filtered.size() + " / " + allRooms.size() + " phòng");
        renderFloorMap(filtered);
    }

    private void renderFloorMap(List<Phong> rooms) {
        containerTang.getChildren().clear();

        if (rooms.isEmpty()) {
            Label emptyLabel = new Label("Không có phòng phù hợp với bộ lọc.");
            emptyLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px;");
            containerTang.getChildren().add(emptyLabel);
            return;
        }

        Map<Integer, List<Phong>> byFloor = rooms.stream()
                .collect(Collectors.groupingBy(
                        Phong::getTang,
                        TreeMap::new,
                        Collectors.toList()
                ));

        for (Map.Entry<Integer, List<Phong>> entry : byFloor.entrySet()) {
            int tang = entry.getKey();
            List<Phong> floorRooms = entry.getValue().stream()
                    .sorted(Comparator.comparing(p -> nullToEmpty(p.getMaPhong())))
                    .toList();

            VBox floorSection = new VBox(10.0);
            floorSection.setPadding(new Insets(12.0));
            floorSection.setStyle(
                    "-fx-background-color: #f8fafc;" +
                            "-fx-background-radius: 8;" +
                            "-fx-border-color: #e2e8f0;" +
                            "-fx-border-radius: 8;"
            );

            Label floorTitle = new Label("Tầng " + tang + " (" + floorRooms.size() + " phòng)");
            floorTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

            FlowPane roomGrid = new FlowPane(12.0, 12.0);
            for (Phong room : floorRooms) {
                roomGrid.getChildren().add(createRoomCard(room));
            }

            floorSection.getChildren().addAll(floorTitle, roomGrid);
            containerTang.getChildren().add(floorSection);
        }
    }

    private VBox createRoomCard(Phong room) {
        String status = nullToEmpty(room.getTrangThai());
        String normalized = status.toLowerCase();

        String bgColor;
        String borderColor;
        String statusColor;

        if (normalized.contains("đang sử dụng") || normalized.contains("đang ở")) {
            // Màu xanh lá: Đang sử dụng
            bgColor = "#dcfce7";
            borderColor = "#16a34a";
            statusColor = "#15803d";
        } else if (normalized.contains("trống")) {
            // Màu xanh dương: Còn trống
            bgColor = "#dbeafe";
            borderColor = "#2563eb";
            statusColor = "#1d4ed8";
        } else if (normalized.contains("bảo trì")) {
            // Màu vàng cam: Bảo trì
            bgColor = "#fef3c7";
            borderColor = "#d97706";
            statusColor = "#b45309";
        } else {
            // Màu xám: Trạng thái khác / chưa rõ
            bgColor = "#f1f5f9";
            borderColor = "#64748b";
            statusColor = "#475569";
        }

        VBox card = new VBox(4.0);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(160.0);
        card.setPadding(new Insets(10.0));
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-border-color: " + borderColor + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        Label lblMaPhong = new Label(nullToEmpty(room.getMaPhong()));
        lblMaPhong.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblTrangThai = new Label(status.isEmpty() ? "Chưa rõ" : status);
        lblTrangThai.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + statusColor + ";");

        Label lblDienTich = new Label(room.getDienTich() + " m²");
        lblDienTich.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        card.getChildren().addAll(lblMaPhong, lblTrangThai, lblDienTich);
        card.setOnMouseClicked(e -> showRoomInfo(room));
        return card;
    }

    private void showRoomInfo(Phong room) {
        String info = """
                Mã phòng: %s
                Tầng: %d
                Diện tích: %s m²
                Giá thuê cơ bản: %s
                Trạng thái: %s
                Ghi chú: %s
                """.formatted(
                nullToEmpty(room.getMaPhong()),
                room.getTang(),
                room.getDienTich(),
                room.getGiaCoBan(),
                nullToEmpty(room.getTrangThai()),
                nullToEmpty(room.getGhiChu())
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chi tiết phòng " + nullToEmpty(room.getMaPhong()));
        alert.setHeaderText("Thông tin phòng trên sơ đồ tầng");
        alert.setContentText(info);
        alert.showAndWait();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
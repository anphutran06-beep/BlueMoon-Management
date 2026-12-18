package vn.bluemoon.controller;

import javafx.fxml.FXML;

/**
 * Controller điều phối màn hình Thu tiền (FT-05) & Báo cáo doanh thu (FT-08).
 */
public class ThuTienController {

    @FXML private ThanhToanTabController thanhToanTabController;
    @FXML private BaoCaoTabController baoCaoTabController;

    @FXML
    public void initialize() {
        if (thanhToanTabController != null && baoCaoTabController != null) {
            thanhToanTabController.setOnDataChanged(() -> baoCaoTabController.loadReports());
        }
    }
}

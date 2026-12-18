# Regression Checklist & Nhật ký khắc phục lỗi — Module Dev 3

## 1. Các lỗi đã phát hiện & xử lý trong quá trình phát triển

| ID | Mô tả vấn đề | Nguyên nhân | Cách khắc phục | Trạng thái |
| :-: | :--- | :--- | :--- | :--- |
| BUG-D3-01 | Các nút và ComboBox ở thanh lọc Tab 1 & Tab 2 bị co ngắn thành `Tải ...`, `Tấ...`, `2...` ở kích thước cửa sổ mặc định | `HBox` chia đều không gian khi chưa đặt `minWidth="-Infinity"` và độ rộng `ComboBox` hơi hẹp | Bổ sung `minWidth="-Infinity"` cho các nút/nhãn và tăng `prefWidth` cho `cbFilterMonth`, `cbFilterYear`, `cbReportYear` | Đã sửa |
| BUG-D3-02 | Tab 2 (`Báo cáo`) không tự cập nhật số liệu ngay sau khi xác nhận thu tiền ở Tab 1 | Hai tab trước đây chỉ tải dữ liệu độc lập lúc `initialize()` | Tách `ThanhToanTabController` & `BaoCaoTabController`, truyền callback `onDataChanged` qua `ThuTienController` để tự reload báo cáo khi có giao dịch mới | Đã sửa |
| BUG-D3-03 | File CSV xuất báo cáo mở bằng Excel bị lỗi font tiếng Việt | Thiếu Byte Order Mark (BOM) cho UTF-8 | Ghi header `0xEF, 0xBB, 0xBF` (UTF-8 BOM) trong `ExportUtil.createUtf8BomWriter()` | Đã sửa |

---

## 2. Regression Checklist sau khi tách cấu trúc Tab

- [x] `ThuTienView.fxml` load thành công từ `MainController.handleShowThuTien()` khi chọn menu **Thu tiền & Báo cáo**.
- [x] `ThanhToanTabController` khởi tạo độc lập, nạp danh sách hóa đơn và lọc theo kỳ/trạng thái/từ khóa.
- [x] `BaoCaoTabController` khởi tạo độc lập, nạp biểu đồ cột `BarChart` và bảng công nợ.
- [x] Callback `onDataChanged` hoạt động khi bấm **Xác nhận thu tiền** hoặc **Cập nhật quá hạn**.
- [x] Toàn bộ code `src/main/java` và `src/test/java` biên dịch sạch với JDK 25 (`--release 25`).

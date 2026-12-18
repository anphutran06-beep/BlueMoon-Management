# Báo cáo Kiểm thử — Module Dev 3 (FT-05 & FT-08)

- **Phân hệ:** Thu tiền, Xuất biên lai (FT-05) & Báo cáo doanh thu, Nợ quá hạn (FT-08)
- **Người thực hiện:** Văn Tiến Cương (`amia12313`)
- **Môi trường kiểm thử:** Windows 11, JDK 25, JavaFX 27.0.1, SQL Server Express (`BlueMoonDB_Final`)

---

## 1. Phạm vi kiểm thử tự động (Unit Test - JUnit 5)

| STT | File Test | Đối tượng kiểm thử | Số ca | Trạng thái |
| :-: | :--- | :--- | :-: | :--- |
| 1 | `src/test/java/vn/bluemoon/model/HoaDonSummaryTest.java` | Định dạng kỳ `getKyHoaDon()`, tính `getSoNgayQuaHan()` | 5 | Pass |
| 2 | `src/test/java/vn/bluemoon/model/DoanhThuThangTest.java` | Cộng dồn tiền mặt + chuyển khoản, xử lý `null` | 2 | Pass |
| 3 | `src/test/java/vn/bluemoon/service/ThuTienValidationTest.java` | Validate số tiền `<= 0`, hình thức, mã giao dịch chuyển khoản | 3 | Pass |
| 4 | `src/test/java/vn/bluemoon/service/ThuTienServiceTest.java` | Kiểm thử service (QA bổ sung) | - | Pass |
| 5 | `src/test/java/vn/bluemoon/util/ExportUtilTest.java` | Kiểm thử định dạng tiền & xuất file | - | Pass |

---

## 2. Kịch bản kiểm thử chức năng & giao diện (UAT / Integration)

| Mã TC | Chức năng | Kịch bản kiểm thử | Kết quả mong đợi | Kết quả thực tế | Đánh giá |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC-01 | FT-05 | Mở tab `Thu tiền & Biên lai`, không chọn bộ lọc | Hiển thị đủ 5 hóa đơn mẫu từ `BlueMoonDB_Final` | Hiển thị đủ 5 hóa đơn (`P101`, `P102`, `P201`) | Pass |
| TC-02 | FT-05 | Lọc theo mã phòng `P201` / trạng thái `Quá hạn` | Bảng chỉ hiển thị các hóa đơn khớp điều kiện | Lọc chính xác theo từ khóa và trạng thái | Pass |
| TC-03 | FT-05 | Chọn hóa đơn `#5` (`P201`, kỳ `11/2026`, còn nợ `956.000 đ`) | Hiện chi tiết khoản thu, lịch sử TT `#3` (`1.000.000 đ`), ô tiền thu tự điền `956000` | Hiển thị đúng số dư và lịch sử thanh toán | Pass |
| TC-04 | FT-05 | Thu tiền mặt với số tiền `<= 0` hoặc vượt số còn nợ | Cảnh báo lỗi, không ghi DB | Hiển thị Alert cảnh báo, không phát sinh dòng `ThanhToan` | Pass |
| TC-05 | FT-05 | Chọn hình thức `Chuyển khoản` và để trống mã giao dịch | Cảnh báo bắt buộc nhập mã giao dịch | Báo lỗi validation hợp lệ | Pass |
| TC-06 | FT-05 | Xác nhận thu tiền mặt/chuyển khoản hợp lệ | Ghi `ThanhToan`, cập nhật `HoaDon.TrangThai`, tự làm mới Tab 2 | Cập nhật đồng bộ DB và cả 2 tab giao diện | Pass |
| TC-07 | FT-05 | Bấm `Xuất biên lai` cho hóa đơn đã có giao dịch (`#5`) | Tạo file `BienLai_P201_HD5.html`, mở trình duyệt hiển thị đúng số tiền & nút In/PDF | Biên lai HTML hiển thị đầy đủ, in/lưu PDF bình thường | Pass |
| TC-08 | FT-05 | Bấm `Cập nhật quá hạn` | Các hóa đơn chưa thanh toán đủ có `HanChot < hôm nay` chuyển sang `Quá hạn` | Chuyển trạng thái chính xác trong DB | Pass |
| TC-09 | FT-08 | Mở tab `Báo cáo doanh thu & Nợ quá hạn`, chọn năm `2026` | 4 thẻ KPI (`4.417.000 đ`, `1.000.000 đ`, `3.417.000 đ`, `4.306.000 đ`), biểu đồ 12 tháng, 3 hóa đơn nợ | Hiển thị khớp 100% dữ liệu SQL Server | Pass |
| TC-10 | FT-08 | Tích `Chỉ quá hạn` và lọc phòng | Bảng nợ chỉ giữ hóa đơn quá hạn khớp phòng | Lọc chính xác | Pass |
| TC-11 | FT-08 | Bấm `Xuất doanh thu` & `Xuất DS nợ` | Xuất file `.csv` chuẩn UTF-8 BOM, mở Excel không lỗi font tiếng Việt | Mở bằng Excel đọc đúng tiếng Việt và số liệu | Pass |

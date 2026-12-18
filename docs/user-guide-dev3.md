# Hướng dẫn sử dụng Nghiệp vụ Thu tiền & Báo cáo (FT-05 & FT-08)

## 1. Quy trình Thu tiền & Xuất biên lai (Tab `Thu tiền & Biên lai`)

1. **Tra cứu hóa đơn:**
   - Nhập mã phòng (VD: `P102`), tên chủ hộ hoặc mã hóa đơn vào ô tìm kiếm.
   - Chọn **Tháng / Năm / Trạng thái** rồi bấm **Tìm kiếm**.
   - Bấm **Cập nhật quá hạn** để hệ thống tự chuyển các hóa đơn quá hạn chót (`HanChot < ngày hiện tại`) sang trạng thái `Quá hạn`.
2. **Xem chi tiết & Lịch sử:**
   - Bấm chọn một dòng hóa đơn trên bảng; phía dưới sẽ hiển thị **Chi tiết khoản thu** (`ChiTietHoaDon`) và **Lịch sử thanh toán** (`ThanhToan`).
3. **Xác nhận thu tiền:**
   - Ô **Số tiền thu** tự điền sẵn số tiền còn nợ (có thể sửa nhỏ hơn để thu từng phần).
   - Chọn hình thức **Tiền mặt** hoặc **Chuyển khoản** *(nếu chọn Chuyển khoản, bắt buộc nhập Mã giao dịch)*.
   - Bấm **Xác nhận thu tiền**. Hệ thống ghi nhận giao dịch và tự cập nhật trạng thái hóa đơn thành `Thanh toán một phần` hoặc `Đã thanh toán`.
4. **Xuất biên lai:**
   - Chọn hóa đơn đã có ít nhất 1 giao dịch thu tiền (có thể chọn cụ thể 1 dòng trong tab *Lịch sử thanh toán*), bấm **Xuất biên lai** để lưu file `.html`.
   - File sẽ tự mở trên trình duyệt; bấm nút **In / Lưu PDF** (hoặc `Ctrl + P`) để in hoặc xuất PDF.

---

## 2. Quy trình Xem Báo cáo doanh thu & Nợ quá hạn (Tab `Báo cáo doanh thu & Nợ quá hạn`)

1. Chọn **Năm** cần thống kê rồi bấm **Tải**.
2. Kiểm tra **4 thẻ KPI** ở trên cùng: *Tổng doanh thu năm*, *Thu bằng Tiền mặt*, *Thu Chuyển khoản*, và *Tổng công nợ chưa thu*.
3. Quan sát **Biểu đồ cột** và bảng **Doanh thu theo tháng** bên trái; danh sách hộ còn nợ / quá hạn hiển thị bên phải (tích **Chỉ quá hạn** nếu muốn lọc riêng các hộ trễ hạn).
4. Bấm **Xuất doanh thu** hoặc **Xuất DS nợ** để lưu báo cáo dạng `.csv` (mở trực tiếp bằng Microsoft Excel không bị lỗi font tiếng Việt).

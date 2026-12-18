# Tài liệu Thiết kế UML — Module Dev 3 (Thu tiền & Báo cáo)

Tài liệu mô tả kiến trúc và luồng xử lý của 2 chức năng **FT-05 (Xác nhận thu tiền & Xuất biên lai)** và **FT-08 (Báo cáo doanh thu & Danh sách nợ quá hạn)** trong hệ thống BlueMoon-Management.

---

## 1. Biểu đồ Ca sử dụng (Use Case Overview)

```mermaid
flowchart LR
    NV["Nhân viên / Kế toán / Admin"]
    UC1["Tra cứu & lọc danh sách hóa đơn"]
    UC2["Xem chi tiết khoản thu & lịch sử thanh toán"]
    UC3["Xác nhận thu tiền (Tiền mặt / Chuyển khoản)"]
    UC4["Xuất biên lai thu tiền (HTML / In PDF)"]
    UC5["Cập nhật trạng thái hóa đơn quá hạn"]
    UC6["Xem báo cáo & biểu đồ doanh thu theo tháng"]
    UC7["Tra cứu danh sách hộ nợ / quá hạn & Xuất CSV"]

    NV --> UC1
    NV --> UC2
    NV --> UC3
    NV --> UC4
    NV --> UC5
    NV --> UC6
    NV --> UC7
```

---

## 2. Biểu đồ Hoạt động (Activity Diagram — Quy trình Thu tiền FT-05)

```mermaid
flowchart TD
    Start(["Bắt đầu"]) --> Select["Chọn hóa đơn cần thu tiền"]
    Select --> CheckDebt{"Hóa đơn còn nợ > 0 và chưa hủy?"}
    CheckDebt -- "Không" --> Disable["Khóa nút Xác nhận thu tiền"]
    Disable --> End(["Kết thúc"])
    CheckDebt -- "Có" --> Input["Nhập số tiền, chọn hình thức, nhập mã GD nếu chuyển khoản"]
    Input --> Validate{"Dữ liệu hợp lệ?"}
    Validate -- "Không" --> AlertWarn["Hiển thị cảnh báo lỗi nhập liệu"]
    AlertWarn --> Input
    Validate -- "Có" --> TxBegin["Mở SQL Transaction (autoCommit = false)"]
    TxBegin --> InsertTT["INSERT bảng ThanhToan (Thành công)"]
    InsertTT --> CalcPaid["Tính tổng đã thanh toán của hóa đơn"]
    CalcPaid --> CheckFull{"Tổng đã thu >= Tổng tiền?"}
    CheckFull -- "Đúng" --> UpdateFull["UPDATE HoaDon = Đã thanh toán"]
    CheckFull -- "Sai" --> UpdatePart["UPDATE HoaDon = Thanh toán một phần"]
    UpdateFull --> Commit["Commit Transaction & làm mới bảng"]
    UpdatePart --> Commit
    Commit --> PrintOpt{"Xuất biên lai?"}
    PrintOpt -- "Có" --> Export["Xuất file BienLai_*.html & mở trình duyệt"]
    PrintOpt -- "Không" --> End
    Export --> End
```

---

## 3. Biểu đồ Tuần tự (Sequence Diagram — Xác nhận thu tiền & Xuất biên lai)

```mermaid
sequenceDiagram
    actor User as Kế toán / Quản lý
    participant View as ThanhToanTabController
    participant Svc as ThuTienService
    participant Repo as ThanhToanRepository
    participant DB as SQL Server (BlueMoonDB_Final)
    participant Util as ExportUtil

    User->>View: Chọn hóa đơn, nhập số tiền & hình thức, bấm Xác nhận
    View->>Svc: confirmPayment(maHD, soTien, hinhThuc, maGiaoDich)
    Svc->>Svc: Kiểm tra soTien > 0, hinhThuc hợp lệ, mã GD chuyển khoản
    Svc->>Repo: recordPaymentAndUpdateInvoice(maHD, soTien, hinhThuc, maGiaoDich)
    Repo->>DB: BEGIN TRANSACTION (autoCommit = false)
    Repo->>DB: SELECT TongTien, TrangThai FROM HoaDon WHERE MaHD = ?
    Repo->>DB: SELECT SUM(SoTien) FROM ThanhToan WHERE MaHD = ?
    Repo->>DB: INSERT INTO ThanhToan (...)
    Repo->>DB: UPDATE HoaDon SET TrangThai = ? WHERE MaHD = ?
    Repo->>DB: COMMIT
    Repo-->>Svc: ThanhToanRecord
    Svc-->>View: ThanhToanRecord
    View->>View: Tải lại danh sách hóa đơn & gọi onDataChanged() cập nhật BaoCaoTab
    User->>View: Bấm Xuất biên lai
    View->>Util: exportReceiptHtml(hoaDon, details, payment, outFile)
    Util-->>User: Lưu file HTML và mở trình duyệt để in / lưu PDF
```

---

## 4. Biểu đồ Lớp (Class Diagram — Module Dev 3)

```mermaid
classDiagram
    class ThuTienController {
        -ThanhToanTabController thanhToanTabController
        -BaoCaoTabController baoCaoTabController
        +initialize()
    }
    class ThanhToanTabController {
        -ThuTienService thuTienService
        +loadInvoices()
        -handleConfirmPayment()
        -handleExportReceipt()
        -handleSyncOverdue()
    }
    class BaoCaoTabController {
        -ThuTienService thuTienService
        +loadReports()
        -handleExportRevenueCsv()
        -handleExportOverdueCsv()
    }
    class ThuTienService {
        -HoaDonRepository hoaDonRepository
        -ThanhToanRepository thanhToanRepository
        +syncOverdueStatus() int
        +getInvoices(...) List~HoaDonSummary~
        +getUnpaidOrOverdueInvoices(...) List~HoaDonSummary~
        +confirmPayment(...) ThanhToanRecord
        +getRevenueByMonth(int nam) List~DoanhThuThang~
    }
    class HoaDonRepository {
        +markOverdueInvoices() int
        +findInvoices(...) List~HoaDonSummary~
        +findUnpaidOrOverdueInvoices(...) List~HoaDonSummary~
        +findInvoiceDetails(int maHD) List~ChiTietHoaDonItem~
    }
    class ThanhToanRepository {
        +findByInvoice(int maHD) List~ThanhToanRecord~
        +recordPaymentAndUpdateInvoice(...) ThanhToanRecord
        +findRevenueByMonth(int nam) List~DoanhThuThang~
    }
    class ExportUtil {
        +formatCurrency(BigDecimal) String
        +exportReceiptHtml(...)
        +exportOverdueCsv(...)
        +exportRevenueCsv(...)
    }

    ThuTienController --> ThanhToanTabController
    ThuTienController --> BaoCaoTabController
    ThanhToanTabController --> ThuTienService
    BaoCaoTabController --> ThuTienService
    ThanhToanTabController ..> ExportUtil
    BaoCaoTabController ..> ExportUtil
    ThuTienService --> HoaDonRepository
    ThuTienService --> ThanhToanRepository
```

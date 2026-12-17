# 🏢 BlueMoon - Hệ thống Quản lý Chung cư

Hệ thống phần mềm desktop hỗ trợ Ban quản lý chung cư **BlueMoon** vận hành nghiệp vụ quản lý căn hộ, nhân khẩu, chốt chỉ số điện nước, thu phí dịch vụ và cổng tra cứu dành cho cư dân.

---

## Công nghệ sử dụng

* **Ngôn ngữ & Nền tảng:** Java 21+, JavaFX
* **Công cụ quản lý thư viện & build:** Apache Maven
* **Cơ sở dữ liệu:** Microsoft SQL Server 2019 / 2022 (`BlueMoonDB_Final`)
* **Kiến trúc & Quản lý mã nguồn:** Layered Architecture (Model - Repository - Service - Controller - View), Git & GitHub (Feature Branch Workflow)

---

## Cấu trúc thư mục dự án

```text
BlueMoon-Management/
├── database/
│   └── init_bluemoon.sql           # Script khởi tạo DB, bảng, index, seed data & user app
├── src/
│   └── main/
│       ├── java/vn/bluemoon/
│       │   ├── config/             # Cấu hình kết nối SQL Server (DatabaseConfig.java)
│       │   ├── controller/         # Xử lý sự kiện giao diện JavaFX
│       │   ├── model/              # Các lớp thực thể (Entity / DTO)
│       │   ├── repository/         # Truy vấn dữ liệu trực tiếp với SQL Server (JDBC)
│       │   ├── service/            # Xử lý nghiệp vụ & logic tính toán
│       │   ├── util/               # Các lớp tiện ích (Session, mã hóa, xuất PDF/Excel...)
│       │   └── Main.java           # Điểm khởi chạy ứng dụng (Entry Point)
│       └── resources/              # File giao diện (.fxml), CSS, hình ảnh
├── .gitignore                      # Loại trừ file tạm của IDE & thư mục build
├── pom.xml                         # Khai báo dependencies của Maven
└── README.md                       # Tài liệu hướng dẫn dự án
```

---

## Hướng dẫn cài đặt & Khởi chạy (Dành cho thành viên nhóm)

### Bước 1: Tải mã nguồn về máy
Mở Terminal / Git Bash tại thư mục lưu trữ dự án và chạy lệnh:
```bash
git clone https://github.com/anphutran06-beep/BlueMoon-Management.git
```

### Bước 2: Khởi tạo Database trên SQL Server
1. Đảm bảo SQL Server đã bật **TCP/IP (cổng `1433`)** trong **SQL Server Configuration Manager** và bật chế độ **SQL Server and Windows Authentication mode (Mixed Mode)** (chuột phải Server trong SSMS → **Properties** → **Security**), sau đó khởi động lại dịch vụ SQL Server.
2. Mở **SQL Server Management Studio (SSMS)** và đăng nhập (quyền `sa` hoặc Windows Authentication).
3. Mở file `database/init_bluemoon.sql` trong thư mục dự án và nhấn **Execute (`F5`)**.
4. Script sẽ tự động thiết lập:
   * **Database:** `BlueMoonDB_Final` (kèm các bảng, ràng buộc, index tối ưu và dữ liệu mẫu).
   * **Tài khoản kết nối DB của ứng dụng:** `bluemoon_app` / Mật khẩu: `12345678`.
   * **Tài khoản đăng nhập test trên app:** `admin` / Mật khẩu: `123456` (cùng `nhanvien01`, `cudan_p101`, `cudan_p102`, `cudan_p201`).

### Bước 3: Cấu hình chạy trên IntelliJ IDEA
1. Mở thư mục `BlueMoon-Management` bằng **IntelliJ IDEA** và đợi Maven tự động tải xong các thư viện.
2. Vào menu **Run** -> **Edit Configurations...** -> bấm dấu **`+`** -> chọn **Application**:
   * **Name:** `BlueMoon App`
   * **Main class:** `vn.bluemoon.Main` *(hoặc `vn.bluemoon.Launcher` nếu chạy qua Launcher)*
   * **Environment variables:** Dán chính xác chuỗi sau vào ô này:
     ```text
     BLUEMOON_DB_USER=bluemoon_app;BLUEMOON_DB_PASSWORD=12345678
     ```
3. Bấm **Apply** -> **OK** -> nhấn nút **Run (`▶`)** để kiểm tra kết nối và khởi chạy giao diện.

---

## Phân công nhiệm vụ & Quy ước nhánh Git

⚠️ **Quy tắc bắt buộc:** Nhánh `main` đã được khóa bảo vệ. Tuyệt đối **không commit/push trực tiếp lên `main`**. Mỗi thành viên tự tạo nhánh riêng từ `main` để phát triển chức năng và tạo **Pull Request (PR)** khi hoàn thành.

| Thành viên | Vai trò chính | Nhánh Git (`feature/*`) | Phạm vi chức năng phụ trách |
| :--- | :--- | :--- | :--- |
| **Thành viên 1** | Tech Lead / Architect | `main` / `chore/packaging` | Thiết kế DB 3NF, dựng khung dự án, tối ưu Index (`FT-10`), review PR & đóng gói `.exe` (`FT-14`) |
| **Thành viên 2** | Dev 1 | `feature/phong-cudan` | Quản lý Phòng (`FT-01`), Sơ đồ tầng (`FT-12`), Hồ sơ cư dân (`FT-03`), Xuất khai báo tạm trú (`FT-13`) |
| **Thành viên 3** | Dev 2 | `feature/khoanthu-diennuoc` | Cấu hình khoản thu & lịch sử đơn giá (`FT-02`), Nhập chỉ số điện/nước & sinh hóa đơn (`FT-04`) |
| **Thành viên 4** | Dev 3 | `feature/thutien-baocao` | Xác nhận thu tiền & xuất biên lai (`FT-05`), Báo cáo doanh thu & danh sách nợ quá hạn (`FT-08`) |
| **Thành viên 5** | Dev 4 | `feature/auth-rbac-portal` | Đăng nhập, mã hóa mật khẩu (`FT-11`), Phân quyền RBAC (`FT-09`), Cổng cư dân & xem hóa đơn (`FT-06`, `FT-07`) |
| **Thành viên 6** | QA / Tester / BA | `docs/qa-testing` | Kiểm thử tích hợp, UAT, viết HDSD & Báo cáo kỹ thuật (`FT-14`) |

### Quy trình đẩy code hàng ngày:
```bash
# 1. Tạo nhánh mới (chỉ làm 1 lần đầu tiên)
git checkout -b <ten-nhanh-cua-ban>

# 2. Lưu thay đổi và đẩy lên GitHub
git add .
git commit -m "feat: mo ta ngan gon chuc nang vua lam"
git push -u origin <ten-nhanh-cua-ban>

# 3. Lên GitHub tạo Pull Request (PR) từ nhánh của bạn vào nhánh main
```
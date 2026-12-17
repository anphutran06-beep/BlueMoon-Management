# HƯỚNG DẪN TRIỂN KHAI VÀ CÀI ĐẶT SẢN PHẨM — BLUEMOON

## 1. Yêu cầu hệ thống & Môi trường
- **Hệ điều hành:** Windows 10/11 (64-bit).
- **JDK:** Java 25 (hoặc JDK tương thích với cấu hình `maven.compiler.release` trong `pom.xml`).
- **Cơ sở dữ liệu:** Microsoft SQL Server (SQL Server Express / Developer) và SQL Server Management Studio (SSMS).
- **Công cụ hỗ trợ (tùy chọn):** IntelliJ IDEA (đã tích hợp sẵn Maven) để mở mã nguồn và đóng gói project.

---

## 2. Thiết lập Cơ sở dữ liệu (SQL Server)
1. Mở **SQL Server Configuration Manager** → **SQL Server Network Configuration** → **Protocols for SQLEXPRESS (hoặc MSSQLSERVER)** → đảm bảo **TCP/IP** đang ở trạng thái **Enabled** và lắng nghe tại cổng **1433** (trong tab **IP Addresses** → mục **IPAll** → đặt **TCP Port** = `1433`, xóa trống **TCP Dynamic Ports**).
2. Mở **SSMS**, kết nối vào SQL Server local (`localhost` hoặc `.\SQLEXPRESS`) bằng Windows Authentication → chuột phải tên Server → **Properties** → **Security** → chọn **SQL Server and Windows Authentication mode** (Mixed Mode).
3. Khởi động lại dịch vụ SQL Server trong **SQL Server Configuration Manager** hoặc `services.msc` để áp dụng cấu hình cổng và Mixed Mode.
4. Mở script khởi tạo trong thư mục `database/init_bluemoon.sql` của mã nguồn và chạy (**Execute**) để tạo database **`BlueMoonDB_Final`** cùng toàn bộ bảng, dữ liệu mẫu và tài khoản SQL `bluemoon_app` (mật khẩu `12345678`).
5. Nếu dùng tài khoản SQL khác hoặc kết nối host/cổng khác mặc định `localhost:1433`, có thể cấu hình thêm biến môi trường `BLUEMOON_DB_URL`.

---

## 3. Tải mã nguồn và Đóng gói (Build từ mã nguồn)
1. Clone hoặc tải mã nguồn từ repository GitHub của nhóm:
   ```powershell
   git clone https://github.com/anphutran06-beep/BlueMoon.git
   cd BlueMoon
   ```
2. Mở thư mục project **`BlueMoon`** bằng **IntelliJ IDEA**.
3. Chờ IntelliJ tự động nhận diện Maven project (nếu cần, mở khung **Maven** bên phải → bấm **Reload All Maven Projects `↻`** để tải đầy đủ thư viện JavaFX, `mssql-jdbc` `12.6.1.jre11`, `jbcrypt`, `junit-jupiter`).
4. Trong khung **Maven** → **`bluemoon`** → **`Lifecycle`** → bấm đúp vào **`package`**.
5. Sau khi hiển thị **`BUILD SUCCESS`**, kiểm tra thư mục **`target/`** sẽ thấy file thực thi:
   - `target/bluemoon-1.0-SNAPSHOT.jar`

*(Lưu ý: Có thể chạy kiểm thử đơn vị trước bằng Lifecycle `test` — toàn bộ 76/76 unit tests đều PASS).*

---

## 4. Cấu hình biến môi trường và Khởi chạy ứng dụng
Ứng dụng đọc thông tin đăng nhập SQL Server thông qua 2 biến môi trường:
- `BLUEMOON_DB_USER`
- `BLUEMOON_DB_PASSWORD`

### Cách 1: Chạy nhanh bằng script `start.bat` (Khuyên dùng)
1. Tại thư mục gốc của project (`BlueMoon/`), copy file **`start.bat.example`** và đổi tên bản sao thành **`start.bat`**.
2. Mở `start.bat` bằng Notepad và thay thế bằng tài khoản/mật khẩu SQL Server trên máy của bạn:
   ```bat
   @echo off
   title BlueMoon App
   set BLUEMOON_DB_USER=ten_dang_nhap_sql
   set BLUEMOON_DB_PASSWORD=mat_khau_sql

   java -jar target\bluemoon-1.0-SNAPSHOT.jar
   pause
   ```
3. Lưu file và **click đúp vào `start.bat`** để khởi chạy trực tiếp ứng dụng mà không cần mở IntelliJ.

### Cách 2: Chạy trực tiếp trong IntelliJ IDEA
1. Mở **Run** → **Edit Configurations...** → chọn cấu hình chạy **`Launcher`** (`vn.bluemoon.Launcher`).
2. Tại mục **Environment variables**, thêm:
   ```text
   BLUEMOON_DB_USER=ten_dang_nhap_sql;BLUEMOON_DB_PASSWORD=mat_khau_sql
   ```
3. Bấm **Apply** → **OK**, sau đó nhấn nút **Run (`▶`)**.

---

## 5. Thông tin tài khoản mẫu để chạy thử
Dữ liệu tài khoản được khởi tạo sẵn trong script `init_bluemoon.sql`:

| Vai trò | Tên đăng nhập | Mật khẩu mặc định |
| :--- | :--- | :--- |
| **Admin (Ban quản lý)** | `admin` | `123456` |
| **Nhân viên (Kế toán)** | `nhanvien01` | `123456` |
| **Cư dân (Phòng 101)** | `cudan_p101` | `123456` |
| **Cư dân (Phòng 102)** | `cudan_p102` | `123456` |
| **Cư dân (Phòng 201)** | `cudan_p201` | `123456` |

---

## 6. Xử lý một số lỗi thường gặp
- **`Chua cau hinh bien moi truong database!`:** Kiểm tra lại tên và giá trị 2 biến `BLUEMOON_DB_USER` / `BLUEMOON_DB_PASSWORD` trong file `start.bat` (hoặc Run Configurations trong IntelliJ), đảm bảo không có khoảng trắng thừa quanh dấu `=`.
- **`No suitable driver found for jdbc:sqlserver...`:** Bấm **Reload All Maven Projects** trong IntelliJ và đảm bảo phiên bản `mssql-jdbc` trong `pom.xml` là `12.6.1.jre11`.
- **Lỗi kết nối tới `localhost:1433`:** Kiểm tra dịch vụ SQL Server đang chạy và giao thức TCP/IP (cổng 1433) đã được bật trong SQL Server Configuration Manager.
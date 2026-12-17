-- =====================================================
-- PROJECT: BLUEMOON - QUAN LY CHUNG CU
-- DATABASE: BlueMoonDB_Final
-- DBMS: Microsoft SQL Server
-- =====================================================

USE master;
GO

IF DB_ID('BlueMoonDB_Final') IS NOT NULL
BEGIN
    ALTER DATABASE BlueMoonDB_Final SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE BlueMoonDB_Final;
END
GO

CREATE DATABASE BlueMoonDB_Final;
GO

USE BlueMoonDB_Final;
GO

-- =====================================================
-- 1. TAI KHOAN
-- =====================================================

CREATE TABLE TaiKhoan (
                          MaTK INT IDENTITY(1,1) PRIMARY KEY,
                          TenDangNhap VARCHAR(50) NOT NULL UNIQUE,
                          MatKhauHash VARCHAR(255) NOT NULL,
                          HoTen NVARCHAR(100) NOT NULL,
                          SoDienThoai VARCHAR(20),
                          VaiTro VARCHAR(20) NOT NULL
                              CHECK (VaiTro IN ('ADMIN', 'NHAN_VIEN', 'CU_DAN')),
                          TrangThai BIT NOT NULL DEFAULT 1,
                          NgayTao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

-- =====================================================
-- 2. PHONG / CAN HO (Đã bổ sung DiaChi, GiaCoBan theo FT-01)
-- =====================================================

CREATE TABLE Phong (
                       MaPhong VARCHAR(20) PRIMARY KEY,
                       DiaChi NVARCHAR(255) NULL,
                       Tang INT NOT NULL,
                       DienTich DECIMAL(10,2) NOT NULL
                           CHECK (DienTich > 0),
                       GiaCoBan DECIMAL(18,2) NOT NULL DEFAULT 0
                           CHECK (GiaCoBan >= 0),
                       TrangThai NVARCHAR(30) NOT NULL
        DEFAULT N'Còn trống'
        CHECK (TrangThai IN (
            N'Còn trống',
            N'Đang sử dụng',
            N'Bảo trì'
        )),
                       GhiChu NVARCHAR(255)
);
GO

-- =====================================================
-- 3. HO GIA DINH
-- =====================================================

CREATE TABLE HoGiaDinh (
                           MaHo INT IDENTITY(1,1) PRIMARY KEY,
                           MaPhong VARCHAR(20) NOT NULL
                               FOREIGN KEY REFERENCES Phong(MaPhong),
                           SoHoKhau VARCHAR(30) UNIQUE,
                           NgayDangKy DATE NOT NULL DEFAULT GETDATE(),
                           TrangThaiHo NVARCHAR(20) NOT NULL DEFAULT N'Đang ở'
        CHECK (TrangThaiHo IN (
            N'Đang ở',
            N'Đã chuyển đi'
        )),
                           GhiChu NVARCHAR(255)
);
GO

-- Mỗi phòng chỉ có một hộ đang ở tại một thời điểm.
CREATE UNIQUE INDEX UX_HoGiaDinh_Phong_DangO
    ON HoGiaDinh(MaPhong)
    WHERE TrangThaiHo = N'Đang ở';
GO

-- =====================================================
-- 4. NHAN KHAU (Đã bổ sung SDTDuPhong theo FT-03)
-- =====================================================

CREATE TABLE NhanKhau (
                          MaNhanKhau INT IDENTITY(1,1) PRIMARY KEY,

                          MaHo INT NOT NULL
                              FOREIGN KEY REFERENCES HoGiaDinh(MaHo),

                          MaTK INT NULL
        FOREIGN KEY REFERENCES TaiKhoan(MaTK),

                          HoTen NVARCHAR(100) NOT NULL,
                          CCCD VARCHAR(20) NULL,
                          NgaySinh DATE NULL,
                          GioiTinh NVARCHAR(10),
                          QuanHeChuHo NVARCHAR(30),

                          LaChuHo BIT NOT NULL DEFAULT 0,

                          SoDienThoai VARCHAR(20),
                          SDTDuPhong VARCHAR(20) NULL,
                          DiaChiThuongTru NVARCHAR(255),

                          NgayTao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

-- Một tài khoản chỉ liên kết với tối đa một nhân khẩu.
CREATE UNIQUE INDEX UX_NhanKhau_MaTK
    ON NhanKhau(MaTK)
    WHERE MaTK IS NOT NULL;
GO

-- CCCD không được trùng, nhưng có thể để NULL.
CREATE UNIQUE INDEX UX_NhanKhau_CCCD
    ON NhanKhau(CCCD)
    WHERE CCCD IS NOT NULL;
GO

-- Mỗi hộ chỉ có tối đa một chủ hộ.
CREATE UNIQUE INDEX UX_NhanKhau_ChuHo
    ON NhanKhau(MaHo)
    WHERE LaChuHo = 1;
GO

-- =====================================================
-- 5. BIEN DONG NHAN KHAU
-- =====================================================

CREATE TABLE BienDongNhanKhau (
                                  MaBienDong INT IDENTITY(1,1) PRIMARY KEY,

                                  MaNhanKhau INT NOT NULL
                                      FOREIGN KEY REFERENCES NhanKhau(MaNhanKhau),

                                  LoaiBienDong NVARCHAR(30) NOT NULL
        CHECK (LoaiBienDong IN (
            N'Tạm trú',
            N'Tạm vắng',
            N'Chuyển đến',
            N'Chuyển đi'
        )),

                                  NgayBatDau DATE NOT NULL,
                                  NgayKetThuc DATE NULL,

                                  LyDo NVARCHAR(255),
                                  DiaChiLienQuan NVARCHAR(255),

                                  TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Đang hiệu lực'
        CHECK (TrangThai IN (
            N'Đang hiệu lực',
            N'Đã kết thúc',
            N'Đã hủy'
        )),

                                  CHECK (
                                      NgayKetThuc IS NULL
                                          OR NgayKetThuc >= NgayBatDau
                                      )
);
GO

-- =====================================================
-- 6. DANH MUC KHOAN THU
-- =====================================================

CREATE TABLE DanhMucKhoanThu (
                                 MaKhoanThu INT IDENTITY(1,1) PRIMARY KEY,

                                 TenKhoanThu NVARCHAR(100) NOT NULL UNIQUE,
                                 DonViTinh NVARCHAR(30) NOT NULL,

                                 LoaiPhi VARCHAR(20) NOT NULL
                                     CHECK (LoaiPhi IN (
                                                        'CHI_SO',
                                                        'DIEN_TICH',
                                                        'CO_DINH',
                                                        'TU_NGUYEN'
                                         )),

                                 BatBuoc BIT NOT NULL DEFAULT 1,
                                 TrangThai BIT NOT NULL DEFAULT 1
);
GO

-- =====================================================
-- 7. LICH SU DON GIA
-- =====================================================

CREATE TABLE LichSuDonGia (
                              MaLichSu INT IDENTITY(1,1) PRIMARY KEY,

                              MaKhoanThu INT NOT NULL
                                  FOREIGN KEY REFERENCES DanhMucKhoanThu(MaKhoanThu),

                              DonGia DECIMAL(18,2) NOT NULL
                                  CHECK (DonGia >= 0),

                              NgayApDung DATE NOT NULL,
                              NgayKetThuc DATE NULL,

                              CHECK (
                                  NgayKetThuc IS NULL
                                      OR NgayKetThuc >= NgayApDung
                                  ),

                              CONSTRAINT UQ_LichSuDonGia
                                  UNIQUE (MaKhoanThu, NgayApDung)
);
GO

-- =====================================================
-- 8. CHI SO DIEN NUOC
-- =====================================================

CREATE TABLE ChiSoDienNuoc (
                               MaChiSo INT IDENTITY(1,1) PRIMARY KEY,

                               MaPhong VARCHAR(20) NOT NULL
                                   FOREIGN KEY REFERENCES Phong(MaPhong),

                               Thang INT NOT NULL CHECK (Thang BETWEEN 1 AND 12),
                               Nam INT NOT NULL CHECK (Nam >= 2000),

                               DienCu INT NOT NULL DEFAULT 0,
                               DienMoi INT NOT NULL,

                               NuocCu INT NOT NULL DEFAULT 0,
                               NuocMoi INT NOT NULL,

                               NgayChot DATE NOT NULL DEFAULT GETDATE(),

                               CONSTRAINT UQ_ChiSo_Phong_Ky
                                   UNIQUE (MaPhong, Thang, Nam),

                               CHECK (DienCu >= 0 AND DienMoi >= DienCu),
                               CHECK (NuocCu >= 0 AND NuocMoi >= NuocCu)
);
GO

-- =====================================================
-- 9. HOA DON
-- =====================================================

CREATE TABLE HoaDon (
                        MaHD INT IDENTITY(1,1) PRIMARY KEY,

                        MaHo INT NOT NULL
                            FOREIGN KEY REFERENCES HoGiaDinh(MaHo),

                        Thang INT NOT NULL CHECK (Thang BETWEEN 1 AND 12),
                        Nam INT NOT NULL CHECK (Nam >= 2000),

                        TongTien DECIMAL(18,2) NOT NULL DEFAULT 0
                            CHECK (TongTien >= 0),

                        TrangThai NVARCHAR(30) NOT NULL
        DEFAULT N'Chưa thanh toán'
        CHECK (TrangThai IN (
            N'Chưa thanh toán',
            N'Thanh toán một phần',
            N'Đã thanh toán',
            N'Quá hạn',
            N'Đã hủy'
        )),

                        HanChot DATE NOT NULL,
                        NgayTao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),

                        CONSTRAINT UQ_HoaDon_Ho_Ky
                            UNIQUE (MaHo, Thang, Nam)
);
GO

-- =====================================================
-- 10. CHI TIET HOA DON
-- =====================================================

CREATE TABLE ChiTietHoaDon (
                               MaCTHD INT IDENTITY(1,1) PRIMARY KEY,

                               MaHD INT NOT NULL
                                   FOREIGN KEY REFERENCES HoaDon(MaHD)
        ON DELETE CASCADE,

                               MaKhoanThu INT NOT NULL
                                   FOREIGN KEY REFERENCES DanhMucKhoanThu(MaKhoanThu),

                               SoLuong DECIMAL(18,3) NOT NULL
                                   CHECK (SoLuong >= 0),

                               DonGiaApDung DECIMAL(18,2) NOT NULL
                                   CHECK (DonGiaApDung >= 0),

                               ThanhTien DECIMAL(18,2) NOT NULL
                                   CHECK (ThanhTien >= 0),

                               CONSTRAINT UQ_ChiTiet_HoaDon_KhoanThu
                                   UNIQUE (MaHD, MaKhoanThu)
);
GO

-- =====================================================
-- 11. THANH TOAN
-- =====================================================

CREATE TABLE ThanhToan (
                           MaThanhToan INT IDENTITY(1,1) PRIMARY KEY,

                           MaHD INT NOT NULL
                               FOREIGN KEY REFERENCES HoaDon(MaHD),

                           SoTien DECIMAL(18,2) NOT NULL
                               CHECK (SoTien > 0),

                           HinhThuc NVARCHAR(30) NOT NULL
        CHECK (HinhThuc IN (
            N'Tiền mặt',
            N'Chuyển khoản'
        )),

                           NgayThanhToan DATETIME2 NOT NULL DEFAULT SYSDATETIME(),

                           MaGiaoDich VARCHAR(100) NULL,

                           TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Thành công'
        CHECK (TrangThai IN (
            N'Thành công',
            N'Chờ xác nhận',
            N'Thất bại'
        ))
);
GO

-- =====================================================
-- INDEX PHUC VU TRA CUU (< 2 GIAY THEO FT-10)
-- =====================================================

CREATE INDEX IX_NhanKhau_Ho
    ON NhanKhau(MaHo);

CREATE INDEX IX_NhanKhau_SDT
    ON NhanKhau(SoDienThoai);

CREATE INDEX IX_BienDong_NhanKhau
    ON BienDongNhanKhau(MaNhanKhau);

CREATE INDEX IX_HoaDon_Ky_TrangThai
    ON HoaDon(Nam, Thang, TrangThai);

CREATE INDEX IX_HoaDon_MaHo
    ON HoaDon(MaHo);

CREATE INDEX IX_ThanhToan_MaHD
    ON ThanhToan(MaHD);

CREATE INDEX IX_ChiSo_Phong
    ON ChiSoDienNuoc(MaPhong);

CREATE INDEX IX_ChiTiet_MaKhoanThu
    ON ChiTietHoaDon(MaKhoanThu);
GO

-- =====================================================
-- DU LIEU MAU KHOI TAO (FULL TEST DATA CHO 4 DEV & QA)
-- =====================================================
USE BlueMoonDB_Final;
GO

-- 1. TAI KHOAN (Mật khẩu mặc định của tất cả tài khoản test là: 123456)
INSERT INTO TaiKhoan (TenDangNhap, MatKhauHash, HoTen, SoDienThoai, VaiTro, TrangThai) VALUES
('admin',      '$2a$10$WSVg1XKiu0TGUqDDrtw5S.p70qUxTvh8A6ZO8ylmZXiHgj.mmgT2e', N'Ban Quản Lý BlueMoon',   '0901234567', 'ADMIN',     1),
('nhanvien01', '$2a$10$WSVg1XKiu0TGUqDDrtw5S.p70qUxTvh8A6ZO8ylmZXiHgj.mmgT2e', N'Lê Thu Trang (Kế toán)', '0901000002', 'NHAN_VIEN', 1),
('cudan_p101', '$2a$10$WSVg1XKiu0TGUqDDrtw5S.p70qUxTvh8A6ZO8ylmZXiHgj.mmgT2e', N'Nguyễn Văn Hùng',        '0912345678', 'CU_DAN',    1),
('cudan_p102', '$2a$10$WSVg1XKiu0TGUqDDrtw5S.p70qUxTvh8A6ZO8ylmZXiHgj.mmgT2e', N'Trần Thị Mai Lan',       '0987654321', 'CU_DAN',    1),
('cudan_p201', '$2a$10$WSVg1XKiu0TGUqDDrtw5S.p70qUxTvh8A6ZO8ylmZXiHgj.mmgT2e', N'Lê Hoàng Nam',           '0905112233', 'CU_DAN',    1);
GO

-- 2. PHONG / CAN HO (Đủ 3 trạng thái: Đang sử dụng, Còn trống, Bảo trì)
INSERT INTO Phong (MaPhong, DiaChi, Tang, DienTich, GiaCoBan, TrangThai, GhiChu) VALUES
('P101', N'Tòa A - Chung cư BlueMoon', 1, 65.50, 8000000,  N'Đang sử dụng', N'Căn góc thoáng mát'),
('P102', N'Tòa A - Chung cư BlueMoon', 1, 75.00, 9500000,  N'Đang sử dụng', N'Hộ gia đình ở ổn định'),
('P103', N'Tòa A - Chung cư BlueMoon', 1, 70.00, 8500000,  N'Còn trống',    N'Sẵn sàng bàn giao'),
('P201', N'Tòa A - Chung cư BlueMoon', 2, 65.50, 8000000,  N'Đang sử dụng', N'Có trẻ nhỏ'),
('P202', N'Tòa A - Chung cư BlueMoon', 2, 85.00, 11000000, N'Đang sử dụng', N'Căn 3 phòng ngủ'),
('P203', N'Tòa A - Chung cư BlueMoon', 2, 60.00, 7500000,  N'Bảo trì',      N'Đang bảo trì hệ thống điều hòa'),
('P301', N'Tòa A - Chung cư BlueMoon', 3, 70.00, 8500000,  N'Còn trống',    N'Mới sơn sửa'),
('P302', N'Tòa A - Chung cư BlueMoon', 3, 65.50, 8000000,  N'Đang sử dụng', N'Khách thuê công tác');
GO

-- 3. HO GIA DINH (Gắn với 5 phòng Đang sử dụng -> MaHo tự tăng từ 1 đến 5)
INSERT INTO HoGiaDinh (MaPhong, SoHoKhau, NgayDangKy, TrangThaiHo, GhiChu) VALUES
('P101', 'SHK-2025-001', '2025-03-15', N'Đang ở', N'Hộ gia đình 3 người'),
('P102', 'SHK-2025-002', '2025-06-01', N'Đang ở', N'Hộ gia đình 2 người'),
('P201', 'SHK-2024-003', '2024-11-10', N'Đang ở', N'Cư dân lâu năm'),
('P202', 'SHK-2025-004', '2025-01-20', N'Đang ở', N'Hộ gia đình 3 thế hệ'),
('P302', 'SHK-2026-005', '2026-09-05', N'Đang ở', N'Đăng ký tạm trú dài hạn');
GO

-- 4. NHAN KHAU (Chủ hộ có LaChuHo = 1, liên kết MaTK cho 3 chủ hộ để test Cổng cư dân)
INSERT INTO NhanKhau (MaHo, MaTK, HoTen, CCCD, NgaySinh, GioiTinh, QuanHeChuHo, LaChuHo, SoDienThoai, SDTDuPhong, DiaChiThuongTru) VALUES
(1, 3,    N'Nguyễn Văn Hùng',  '001088001234', '1988-04-12', N'Nam', N'Chủ hộ', 1, '0912345678', '0912000111', N'P101 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(1, NULL, N'Đỗ Thu Hà',        '001190005678', '1990-08-25', N'Nữ',  N'Vợ',     0, '0912345679', NULL,         N'P101 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(1, NULL, N'Nguyễn Minh Khôi', NULL,           '2016-09-10', N'Nam', N'Con',    0, NULL,         NULL,         N'P101 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(2, 4,    N'Trần Thị Mai Lan', '034195002211', '1995-11-02', N'Nữ',  N'Chủ hộ', 1, '0987654321', '0987000222', N'Thái Bình (Tạm trú tại P102 BlueMoon)'),
(2, NULL, N'Trần Quốc Bảo',    '034098003344', '1998-02-14', N'Nam', N'Em trai',0, '0987654322', NULL,         N'Thái Bình (Tạm trú tại P102 BlueMoon)'),
(3, 5,    N'Lê Hoàng Nam',     '001085007788', '1985-01-30', N'Nam', N'Chủ hộ', 1, '0905112233', '0905000333', N'P201 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(3, NULL, N'Lê Thảo Vy',       NULL,           '2018-05-14', N'Nữ',  N'Con',    0, NULL,         NULL,         N'P201 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(4, NULL, N'Phạm Minh Tuấn',   '027082006655', '1982-12-19', N'Nam', N'Chủ hộ', 1, '0936889900', '0936000444', N'P202 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(4, NULL, N'Nguyễn Thị Hương', '027184001122', '1984-07-08', N'Nữ',  N'Vợ',     0, '0936889901', NULL,         N'P202 Tòa A BlueMoon, Khương Đình, Hà Nội'),
(5, NULL, N'Vũ Ngọc Ánh',      '036199008877', '1999-03-22', N'Nữ',  N'Chủ hộ', 1, '0977445566', NULL,         N'Nam Định (Tạm trú tại P302 BlueMoon)');
GO

-- 5. BIEN DONG NHAN KHAU
INSERT INTO BienDongNhanKhau (MaNhanKhau, LoaiBienDong, NgayBatDau, NgayKetThuc, LyDo, DiaChiLienQuan, TrangThai) VALUES
(4,  N'Tạm trú',  '2025-06-01', '2027-06-01', N'Làm việc tại Hà Nội',          N'Xã Đông Hưng, Tỉnh Thái Bình', N'Đang hiệu lực'),
(5,  N'Tạm trú',  '2025-06-01', '2027-06-01', N'Học tập và làm việc tại Hà Nội', N'Xã Đông Hưng, Tỉnh Thái Bình', N'Đang hiệu lực'),
(10, N'Tạm trú',  '2026-09-05', '2027-09-05', N'Công tác dài hạn',              N'Huyện Giao Thủy, Tỉnh Nam Định', N'Đang hiệu lực'),
(9,  N'Tạm vắng', '2026-12-01', '2026-12-20', N'Về quê thăm gia đình',          N'TP. Bắc Ninh, Tỉnh Bắc Ninh',   N'Đang hiệu lực');
GO

-- 6. DANH MUC KHOAN THU & LICH SU DON GIA
INSERT INTO DanhMucKhoanThu (TenKhoanThu, DonViTinh, LoaiPhi, BatBuoc) VALUES
(N'Tiền điện sinh hoạt',             N'kWh', 'CHI_SO',    1),
(N'Tiền nước sinh hoạt',             N'm3',  'CHI_SO',    1),
(N'Phí dịch vụ chung cư',            N'm2',  'DIEN_TICH', 1),
(N'Phí quản lý vận hành',            N'm2',  'DIEN_TICH', 1),
(N'Quỹ tự nguyện phường Khương Đình', N'Hộ',  'TU_NGUYEN', 0);
GO

INSERT INTO LichSuDonGia (MaKhoanThu, DonGia, NgayApDung) VALUES
(1, 3500,  '2026-01-01'),
(2, 15000, '2026-01-01'),
(3, 5000,  '2026-01-01'),
(4, 7000,  '2026-01-01'),
(5, 50000, '2026-01-01');
GO

-- 7. CHI SO DIEN NUOC THANG 10 & 11/2026
INSERT INTO ChiSoDienNuoc (MaPhong, Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, NgayChot) VALUES
('P101', 10, 2026, 1200, 1380, 140, 155, '2026-10-28'),
('P101', 11, 2026, 1380, 1590, 155, 172, '2026-11-28'),
('P102', 11, 2026, 850,  970,  90,  102, '2026-11-28'),
('P201', 11, 2026, 2100, 2340, 210, 232, '2026-11-28'),
('P202', 11, 2026, 3050, 3410, 315, 348, '2026-11-28'),
('P302', 11, 2026, 410,  505,  45,  54,  '2026-11-28');
GO

-- 8. HOA DON, CHI TIET HOA DON & THANH TOAN
INSERT INTO HoaDon (MaHo, Thang, Nam, TongTien, TrangThai, HanChot) VALUES
(1, 10, 2026, 1641000, N'Đã thanh toán',       '2026-11-10'),
(3, 10, 2026, 1850000, N'Quá hạn',             '2026-11-10'),
(1, 11, 2026, 1776000, N'Đã thanh toán',       '2026-12-10'),
(2, 11, 2026, 1500000, N'Chưa thanh toán',     '2026-12-10'),
(3, 11, 2026, 1956000, N'Thanh toán một phần', '2026-12-10');
GO

INSERT INTO ChiTietHoaDon (MaHD, MaKhoanThu, SoLuong, DonGiaApDung, ThanhTien) VALUES
(3, 1, 210.000, 3500,  735000),
(3, 2, 17.000,  15000, 255000),
(3, 3, 65.500,  5000,  327500),
(3, 4, 65.500,  7000,  458500),
(4, 1, 120.000, 3500,  420000),
(4, 2, 12.000,  15000, 180000),
(4, 3, 75.000,  5000,  375000),
(4, 4, 75.000,  7000,  525000);
GO

INSERT INTO ThanhToan (MaHD, SoTien, HinhThuc, NgayThanhToan, MaGiaoDich, TrangThai) VALUES
(1, 1641000, N'Chuyển khoản', '2026-11-05 14:20:00', 'VCB2026110501', N'Thành công'),
(3, 1776000, N'Chuyển khoản', '2026-12-03 19:45:00', 'MB2026120399',  N'Thành công'),
(5, 1000000, N'Tiền mặt',     '2026-12-05 09:30:00', NULL,            N'Thành công');
GO

PRINT N'Tao Database BlueMoonDB_Final va nap day du du lieu test thanh cong!';
GO

-- =====================================================
-- bluemoon_app
-- =====================================================
USE master;
GO
IF NOT EXISTS (SELECT * FROM sys.server_principals WHERE name = N'bluemoon_app')
    CREATE LOGIN bluemoon_app WITH PASSWORD = N'12345678', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF;
ELSE
    ALTER LOGIN bluemoon_app WITH PASSWORD = N'12345678', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF;
GO
ALTER LOGIN bluemoon_app ENABLE;
GO

USE BlueMoonDB_Final;
GO
IF NOT EXISTS (SELECT * FROM sys.database_principals WHERE name = N'bluemoon_app')
    CREATE USER bluemoon_app FOR LOGIN bluemoon_app;
ELSE
    ALTER USER bluemoon_app WITH LOGIN = bluemoon_app;
GO

ALTER ROLE db_datareader ADD MEMBER bluemoon_app;
ALTER ROLE db_datawriter ADD MEMBER bluemoon_app;
GO
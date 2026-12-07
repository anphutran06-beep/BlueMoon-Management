-- =====================================================
-- PROJECT: BLUEMOON - QUAN LY CHUNG CU
-- DATABASE: BlueMoonDB_Final
-- DBMS: Microsoft SQL Server
-- =====================================================

IF DB_ID('BlueMoonDB_Final') IS NULL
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
-- DU LIEU MAU KHOI TAO (SEED DATA DE TEST)
-- =====================================================

-- Danh mục khoản thu chuẩn theo đề bài BlueMoon
INSERT INTO DanhMucKhoanThu (TenKhoanThu, DonViTinh, LoaiPhi, BatBuoc) VALUES
(N'Tiền điện sinh hoạt', N'kWh', 'CHI_SO', 1),
(N'Tiền nước sinh hoạt', N'm3', 'CHI_SO', 1),
(N'Phí dịch vụ chung cư', N'm2', 'DIEN_TICH', 1),
(N'Phí quản lý vận hành', N'm2', 'DIEN_TICH', 1),
(N'Quỹ tự nguyện phường Khương Đình', N'Hộ', 'TU_NGUYEN', 0);

-- Đơn giá áp dụng ban đầu
INSERT INTO LichSuDonGia (MaKhoanThu, DonGia, NgayApDung) VALUES
                                                              (1, 3500, '2026-01-01'),
                                                              (2, 15000, '2026-01-01'),
                                                              (3, 5000, '2026-01-01'),
                                                              (4, 7000, '2026-01-01'),
                                                              (5, 50000, '2026-01-01');

-- Một vài phòng mẫu để hiển thị lên sơ đồ tầng
INSERT INTO Phong (MaPhong, DiaChi, Tang, DienTich, GiaCoBan, TrangThai) VALUES
                                                                             ('P101', N'Tòa A - Chung cư BlueMoon', 1, 65.5, 8000000, N'Còn trống'),
                                                                             ('P102', N'Tòa A - Chung cư BlueMoon', 1, 75.0, 9500000, N'Còn trống'),
                                                                             ('P201', N'Tòa A - Chung cư BlueMoon', 2, 65.5, 8000000, N'Còn trống'),
                                                                             ('P202', N'Tòa A - Chung cư BlueMoon', 2, 85.0, 11000000, N'Còn trống');
INSERT INTO TaiKhoan (TenDangNhap, MatKhauHash, HoTen, SoDienThoai, VaiTro, TrangThai) VALUES
    ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', N'Ban Quản Lý BlueMoon', '0901234567', 'ADMIN', 1);
GO


PRINT N'Tao Database BlueMoonDB_Final va du lieu mau thanh cong!';
GO



-- =====================================================
-- bluemoon_app
-- =====================================================
USE master;
GO
IF NOT EXISTS (SELECT * FROM sys.server_principals WHERE name = N'bluemoon_app')
    CREATE LOGIN bluemoon_app WITH PASSWORD = '12345678';
GO

USE BlueMoonDB_Final;
GO
IF NOT EXISTS (SELECT * FROM sys.database_principals WHERE name = N'bluemoon_app')
    CREATE USER bluemoon_app FOR LOGIN bluemoon_app;
GO

ALTER ROLE db_datareader ADD MEMBER bluemoon_app;
ALTER ROLE db_datawriter ADD MEMBER bluemoon_app;
GO
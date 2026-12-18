-- =====================================================
-- SQL KIEM TRA & DOI CHIEU DU LIEU MODULE DEV 3 (FT-05, FT-08)
-- Database: BlueMoonDB_Final
-- =====================================================
USE BlueMoonDB_Final;
GO

-- 1. Doi chieu tong tien hoa don, so da thu va so con no tung hoa don
SELECT hd.MaHD,
       hgd.MaPhong,
       nk.HoTen AS ChuHo,
       hd.Thang,
       hd.Nam,
       hd.TongTien,
       COALESCE(SUM(CASE WHEN tt.TrangThai = N'Thành công' THEN tt.SoTien ELSE 0 END), 0) AS DaThanhToan,
       hd.TongTien - COALESCE(SUM(CASE WHEN tt.TrangThai = N'Thành công' THEN tt.SoTien ELSE 0 END), 0) AS ConNo,
       hd.HanChot,
       hd.TrangThai
FROM HoaDon hd
INNER JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
LEFT JOIN ThanhToan tt ON hd.MaHD = tt.MaHD
GROUP BY hd.MaHD, hgd.MaPhong, nk.HoTen, hd.Thang, hd.Nam, hd.TongTien, hd.HanChot, hd.TrangThai
ORDER BY hd.Nam DESC, hd.Thang DESC, hgd.MaPhong ASC;
GO

-- 2. Thong ke doanh thu theo thang trong nam 2026 (tach Tien mat / Chuyen khoan)
SELECT YEAR(NgayThanhToan) AS Nam,
       MONTH(NgayThanhToan) AS Thang,
       SUM(CASE WHEN HinhThuc = N'Tiền mặt' THEN SoTien ELSE 0 END) AS TienMat,
       SUM(CASE WHEN HinhThuc = N'Chuyển khoản' THEN SoTien ELSE 0 END) AS ChuyenKhoan,
       SUM(SoTien) AS TongDoanhThu,
       COUNT(*) AS SoGiaoDich
FROM ThanhToan
WHERE TrangThai = N'Thành công'
  AND YEAR(NgayThanhToan) = 2026
GROUP BY YEAR(NgayThanhToan), MONTH(NgayThanhToan)
ORDER BY Thang ASC;
GO

-- 3. Danh sach ho con no / qua han chot
SELECT hd.MaHD,
       hgd.MaPhong,
       nk.HoTen AS ChuHo,
       nk.SoDienThoai,
       hd.Thang,
       hd.Nam,
       hd.TongTien - COALESCE(tt.DaThu, 0) AS ConNo,
       hd.HanChot,
       DATEDIFF(DAY, hd.HanChot, CAST(GETDATE() AS DATE)) AS SoNgayQuaHan,
       hd.TrangThai
FROM HoaDon hd
INNER JOIN HoGiaDinh hgd ON hd.MaHo = hgd.MaHo
LEFT JOIN NhanKhau nk ON hgd.MaHo = nk.MaHo AND nk.LaChuHo = 1
LEFT JOIN (
    SELECT MaHD, SUM(SoTien) AS DaThu
    FROM ThanhToan
    WHERE TrangThai = N'Thành công'
    GROUP BY MaHD
) tt ON hd.MaHD = tt.MaHD
WHERE hd.TrangThai IN (N'Chưa thanh toán', N'Thanh toán một phần', N'Quá hạn')
  AND (hd.TongTien - COALESCE(tt.DaThu, 0)) > 0
ORDER BY hd.HanChot ASC;
GO

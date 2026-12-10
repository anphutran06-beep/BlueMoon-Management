package vn.bluemoon.service;

import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.DoanhThuThang;
import vn.bluemoon.model.HoaDonSummary;
import vn.bluemoon.model.ThanhToanRecord;
import vn.bluemoon.repository.HoaDonRepository;
import vn.bluemoon.repository.ThanhToanRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ThuTienService {
    private final HoaDonRepository hoaDonRepository;
    private final ThanhToanRepository thanhToanRepository;

    public ThuTienService() {
        this.hoaDonRepository = new HoaDonRepository();
        this.thanhToanRepository = new ThanhToanRepository();
    }

    public int syncOverdueStatus() throws SQLException {
        return hoaDonRepository.markOverdueInvoices();
    }

    public List<HoaDonSummary> getInvoices(Integer thang, Integer nam, String trangThai, String keyword)
            throws SQLException {
        return hoaDonRepository.findInvoices(thang, nam, trangThai, keyword);
    }

    public List<HoaDonSummary> getUnpaidOrOverdueInvoices(Integer nam, boolean onlyOverdue, String keyword)
            throws SQLException {
        return hoaDonRepository.findUnpaidOrOverdueInvoices(nam, onlyOverdue, keyword);
    }

    public List<ChiTietHoaDonItem> getInvoiceDetails(int maHD) throws SQLException {
        return hoaDonRepository.findInvoiceDetails(maHD);
    }

    public List<ThanhToanRecord> getPaymentHistory(int maHD) throws SQLException {
        return thanhToanRepository.findByInvoice(maHD);
    }

    public ThanhToanRecord confirmPayment(int maHD, BigDecimal soTien, String hinhThuc, String maGiaoDich)
            throws SQLException {
        if (soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền thu phải lớn hơn 0.");
        }
        if (hinhThuc == null || (!"Tiền mặt".equals(hinhThuc) && !"Chuyển khoản".equals(hinhThuc))) {
            throw new IllegalArgumentException("Hình thức thanh toán không hợp lệ.");
        }
        if ("Chuyển khoản".equals(hinhThuc) && (maGiaoDich == null || maGiaoDich.isBlank())) {
            throw new IllegalArgumentException("Vui lòng nhập mã giao dịch khi thanh toán chuyển khoản.");
        }
        return thanhToanRepository.recordPaymentAndUpdateInvoice(maHD, soTien, hinhThuc, maGiaoDich);
    }

    public List<DoanhThuThang> getRevenueByMonth(int nam) throws SQLException {
        return thanhToanRepository.findRevenueByMonth(nam);
    }
}

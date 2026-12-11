package vn.bluemoon.service;

import vn.bluemoon.model.DanhMucKhoanThu;
import vn.bluemoon.model.KhoanThuHienHanhDTO;
import vn.bluemoon.model.LichSuDonGia;
import vn.bluemoon.repository.DanhMucKhoanThuRepository;
import vn.bluemoon.repository.LichSuDonGiaRepository;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Nghiệp vụ quản lý danh mục khoản thu, bảng giá và lịch sử đơn giá (FT-02).
 */
public class KhoanThuService {

    public static final String LOAI_CHI_SO = "CHI_SO";
    public static final String LOAI_DIEN_TICH = "DIEN_TICH";
    public static final String LOAI_CO_DINH = "CO_DINH";
    public static final String LOAI_TU_NGUYEN = "TU_NGUYEN";

    private static final Set<String> VALID_LOAI_PHI = Set.of(
            LOAI_CHI_SO, LOAI_DIEN_TICH, LOAI_CO_DINH, LOAI_TU_NGUYEN
    );

    private final DanhMucKhoanThuRepository danhMucRepository;
    private final LichSuDonGiaRepository lichSuDonGiaRepository;

    public KhoanThuService() {
        this(new DanhMucKhoanThuRepository(), new LichSuDonGiaRepository());
    }

    public KhoanThuService(DanhMucKhoanThuRepository danhMucRepository,
                           LichSuDonGiaRepository lichSuDonGiaRepository) {
        this.danhMucRepository = danhMucRepository;
        this.lichSuDonGiaRepository = lichSuDonGiaRepository;
    }

    public List<KhoanThuHienHanhDTO> layTatCaKhoanThu() throws SQLException {
        return layDanhSachKhoanThu(null, null, null);
    }

    public List<KhoanThuHienHanhDTO> layDanhSachKhoanThu(String keyword, String loaiPhi, Boolean trangThai)
            throws SQLException {
        requireAccessIfLoggedIn();
        String normalizedLoai = (loaiPhi == null || loaiPhi.isBlank() || "Tất cả".equalsIgnoreCase(loaiPhi.trim()))
                ? null
                : loaiPhi.trim().toUpperCase(Locale.ROOT);
        return danhMucRepository.findWithCurrentPrice(keyword, normalizedLoai, trangThai);
    }

    public DanhMucKhoanThu layKhoanThuTheoId(int maKhoanThu) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        return danhMucRepository.findById(maKhoanThu);
    }

    public List<LichSuDonGia> layLichSuDonGia(int maKhoanThu) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        return lichSuDonGiaRepository.findByMaKhoanThu(maKhoanThu);
    }

    public LichSuDonGia layDonGiaHieuLuc(int maKhoanThu, LocalDate ngayMucTieu) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        LocalDate target = (ngayMucTieu != null) ? ngayMucTieu : LocalDate.now();
        return lichSuDonGiaRepository.findEffectivePrice(maKhoanThu, target);
    }

    /**
     * Tạo mới khoản thu kèm đơn giá ban đầu trong 1 transaction.
     * Nếu LoaiPhi là TU_NGUYEN thì luôn đặt BatBuoc = false (0).
     */
    public int themKhoanThu(String tenKhoanThu,
                            String donViTinh,
                            String loaiPhi,
                            boolean batBuoc,
                            BigDecimal donGiaBanDau,
                            LocalDate ngayApDung) throws SQLException {
        requireAccessIfLoggedIn();

        String normalizedTen = validateTenKhoanThu(tenKhoanThu);
        String normalizedDvt = validateDonViTinh(donViTinh);
        String normalizedLoaiPhi = validateLoaiPhi(loaiPhi);
        if (donGiaBanDau == null || donGiaBanDau.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá ban đầu phải lớn hơn hoặc bằng 0.");
        }
        LocalDate effectiveDate = (ngayApDung != null) ? ngayApDung : LocalDate.now();

        if (danhMucRepository.existsByTenKhoanThu(normalizedTen, null)) {
            throw new IllegalArgumentException("Tên khoản thu '" + normalizedTen + "' đã tồn tại.");
        }

        boolean effectiveBatBuoc = !LOAI_TU_NGUYEN.equals(normalizedLoaiPhi) && batBuoc;
        DanhMucKhoanThu khoanThu = new DanhMucKhoanThu(
                0,
                normalizedTen,
                normalizedDvt,
                normalizedLoaiPhi,
                effectiveBatBuoc,
                true
        );

        return danhMucRepository.insertWithInitialPrice(
                khoanThu,
                donGiaBanDau.setScale(2, RoundingMode.HALF_UP),
                effectiveDate
        );
    }

    /**
     * Cập nhật thông tin danh mục khoản thu (không làm thay đổi đơn giá hay hóa đơn cũ).
     */
    public void capNhatKhoanThu(int maKhoanThu,
                                String tenKhoanThu,
                                String donViTinh,
                                String loaiPhi,
                                boolean batBuoc,
                                boolean trangThai) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }

        DanhMucKhoanThu existing = danhMucRepository.findById(maKhoanThu);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy khoản thu #" + maKhoanThu + ".");
        }

        String normalizedTen = validateTenKhoanThu(tenKhoanThu);
        String normalizedDvt = validateDonViTinh(donViTinh);
        String normalizedLoaiPhi = validateLoaiPhi(loaiPhi);

        if (danhMucRepository.existsByTenKhoanThu(normalizedTen, maKhoanThu)) {
            throw new IllegalArgumentException("Tên khoản thu '" + normalizedTen + "' đã tồn tại.");
        }

        boolean effectiveBatBuoc = !LOAI_TU_NGUYEN.equals(normalizedLoaiPhi) && batBuoc;
        DanhMucKhoanThu updated = new DanhMucKhoanThu(
                maKhoanThu,
                normalizedTen,
                normalizedDvt,
                normalizedLoaiPhi,
                effectiveBatBuoc,
                trangThai
        );
        danhMucRepository.update(updated);
    }

    /**
     * Đổi đơn giá mới cho khoản thu theo nguyên tắc lưu lịch sử (SCD Type 2):
     * đóng bản ghi hiện hành (NgayKetThuc = ngayApDungMoi - 1) và thêm bản ghi mới,
     * tuyệt đối không làm thay đổi DonGiaApDung của các ChiTietHoaDon cũ.
     */
    public LichSuDonGia doiDonGiaMoi(int maKhoanThu, BigDecimal donGiaMoi, LocalDate ngayApDungMoi)
            throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        if (donGiaMoi == null || donGiaMoi.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá mới phải lớn hơn hoặc bằng 0.");
        }
        if (ngayApDungMoi == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày áp dụng đơn giá mới.");
        }

        DanhMucKhoanThu existing = danhMucRepository.findById(maKhoanThu);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy khoản thu #" + maKhoanThu + ".");
        }

        LichSuDonGia currentOpen = lichSuDonGiaRepository.findCurrentOpenPrice(maKhoanThu);
        if (currentOpen != null && !ngayApDungMoi.isAfter(currentOpen.getNgayApDung())) {
            throw new IllegalArgumentException(
                    "Ngày áp dụng mới (" + ngayApDungMoi
                            + ") phải lớn hơn ngày áp dụng hiện tại (" + currentOpen.getNgayApDung()
                            + ") để bảo toàn lịch sử giá.");
        }

        return lichSuDonGiaRepository.updateDonGiaMoi(
                maKhoanThu,
                donGiaMoi.setScale(2, RoundingMode.HALF_UP),
                ngayApDungMoi
        );
    }

    public void doiTrangThaiKhoanThu(int maKhoanThu, boolean trangThai) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        if (danhMucRepository.findById(maKhoanThu) == null) {
            throw new IllegalArgumentException("Không tìm thấy khoản thu #" + maKhoanThu + ".");
        }
        danhMucRepository.updateTrangThai(maKhoanThu, trangThai);
    }

    /**
     * Xóa khoản thu nếu chưa phát sinh trong ChiTietHoaDon,
     * ngược lại vô hiệu hóa mềm (TrangThai = 0) để giữ toàn vẹn dữ liệu hóa đơn cũ.
     *
     * @return true nếu đã xóa hẳn khỏi CSDL, false nếu đã chuyển sang trạng thái ngừng áp dụng.
     */
    public boolean xoaHoacVoHieuHoaKhoanThu(int maKhoanThu) throws SQLException {
        requireAccessIfLoggedIn();
        if (maKhoanThu <= 0) {
            throw new IllegalArgumentException("Mã khoản thu không hợp lệ.");
        }
        if (danhMucRepository.findById(maKhoanThu) == null) {
            throw new IllegalArgumentException("Không tìm thấy khoản thu #" + maKhoanThu + ".");
        }
        return danhMucRepository.deleteOrDeactivate(maKhoanThu);
    }

    private String validateTenKhoanThu(String tenKhoanThu) {
        if (tenKhoanThu == null || tenKhoanThu.isBlank()) {
            throw new IllegalArgumentException("Tên khoản thu không được để trống.");
        }
        String trimmed = tenKhoanThu.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên khoản thu không được vượt quá 100 ký tự.");
        }
        return trimmed;
    }

    private String validateDonViTinh(String donViTinh) {
        if (donViTinh == null || donViTinh.isBlank()) {
            throw new IllegalArgumentException("Đơn vị tính không được để trống.");
        }
        String trimmed = donViTinh.trim();
        if (trimmed.length() > 30) {
            throw new IllegalArgumentException("Đơn vị tính không được vượt quá 30 ký tự.");
        }
        return trimmed;
    }

    private String validateLoaiPhi(String loaiPhi) {
        if (loaiPhi == null || loaiPhi.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn loại phí.");
        }
        String normalized = loaiPhi.trim().toUpperCase(Locale.ROOT);
        if (!VALID_LOAI_PHI.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Loại phí không hợp lệ (chỉ chấp nhận CHI_SO, DIEN_TICH, CO_DINH, TU_NGUYEN).");
        }
        return normalized;
    }

    private void requireAccessIfLoggedIn() {
        UserSession session = UserSession.getInstance();
        if (session.isLoggedIn()) {
            RoleGuard.requireModuleAccess(session, RoleGuard.Module.KHOAN_THU);
        }
    }
}

package vn.bluemoon.service;

import vn.bluemoon.model.ChiSoDienNuocDTO;
import vn.bluemoon.repository.ChiSoDienNuocRepository;
import vn.bluemoon.repository.PhongRepository;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Nghiệp vụ quản lý & kiểm tra hợp lệ chỉ số điện nước theo kỳ (FT-04).
 */
public class ChiSoDienNuocService {

    private final ChiSoDienNuocRepository chiSoRepository;
    private final PhongRepository phongRepository;

    public ChiSoDienNuocService() {
        this(new ChiSoDienNuocRepository(), new PhongRepository());
    }

    public ChiSoDienNuocService(ChiSoDienNuocRepository chiSoRepository, PhongRepository phongRepository) {
        this.chiSoRepository = chiSoRepository;
        this.phongRepository = phongRepository;
    }

    public List<ChiSoDienNuocDTO> layBangChotTheoKy(int thang, int nam) throws SQLException {
        requireAccessIfLoggedIn();
        validateKy(thang, nam);
        return chiSoRepository.findBangChotByKy(thang, nam);
    }

    public List<ChiSoDienNuocDTO> layDanhSachChiSoDaChotTheoKy(int thang, int nam) throws SQLException {
        requireAccessIfLoggedIn();
        validateKy(thang, nam);
        return chiSoRepository.findByKy(thang, nam);
    }

    public ChiSoDienNuocDTO layChiSoKyTruoc(String maPhong, int thang, int nam) throws SQLException {
        requireAccessIfLoggedIn();
        String normalizedPhong = validateMaPhong(maPhong);
        validateKy(thang, nam);
        return chiSoRepository.findPreviousChiSo(normalizedPhong, thang, nam);
    }

    public ChiSoDienNuocDTO layChiSoTheoPhongVaKy(String maPhong, int thang, int nam) throws SQLException {
        requireAccessIfLoggedIn();
        String normalizedPhong = validateMaPhong(maPhong);
        validateKy(thang, nam);
        return chiSoRepository.findByPhongAndKy(normalizedPhong, thang, nam);
    }

    /**
     * Thêm mới hoặc cập nhật chỉ số điện nước cho phòng trong kỳ (Thang, Nam).
     * Chặn chỉnh sửa nếu hóa đơn kỳ đó đã phát sinh thanh toán.
     */
    public ChiSoDienNuocDTO luuChiSoDienNuoc(ChiSoDienNuocDTO dto) throws SQLException {
        requireAccessIfLoggedIn();
        validateChiSo(dto);

        String maPhong = dto.getMaPhong().trim();
        dto.setMaPhong(maPhong);
        if (dto.getNgayChot() == null) {
            dto.setNgayChot(LocalDate.now());
        }

        if (!phongRepository.existsById(maPhong)) {
            throw new IllegalArgumentException("Không tìm thấy phòng '" + maPhong + "' trong hệ thống.");
        }

        ChiSoDienNuocDTO existing = chiSoRepository.findByPhongAndKy(maPhong, dto.getThang(), dto.getNam());
        if (existing != null) {
            String hdStatus = existing.getTrangThaiHoaDon();
            if ("Đã thanh toán".equals(hdStatus) || "Thanh toán một phần".equals(hdStatus)) {
                throw new IllegalStateException(
                        "Phòng " + maPhong + " kỳ " + String.format("%02d/%d", dto.getThang(), dto.getNam())
                                + " đã có hóa đơn ở trạng thái '" + hdStatus + "', không thể sửa chỉ số.");
            }
            dto.setMaChiSo(existing.getMaChiSo());
            chiSoRepository.update(dto);
        } else {
            chiSoRepository.insert(dto);
        }

        ChiSoDienNuocDTO saved = chiSoRepository.findByPhongAndKy(maPhong, dto.getThang(), dto.getNam());
        return saved != null ? saved : dto;
    }

    public void validateChiSo(ChiSoDienNuocDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Dữ liệu chỉ số điện nước không được để trống.");
        }
        validateMaPhong(dto.getMaPhong());
        validateKy(dto.getThang(), dto.getNam());

        if (dto.getDienCu() < 0) {
            throw new IllegalArgumentException("Chỉ số điện cũ phải lớn hơn hoặc bằng 0.");
        }
        if (dto.getDienMoi() < dto.getDienCu()) {
            throw new IllegalArgumentException(
                    "Chỉ số điện mới (" + dto.getDienMoi()
                            + ") phải lớn hơn hoặc bằng chỉ số điện cũ (" + dto.getDienCu() + ").");
        }
        if (dto.getNuocCu() < 0) {
            throw new IllegalArgumentException("Chỉ số nước cũ phải lớn hơn hoặc bằng 0.");
        }
        if (dto.getNuocMoi() < dto.getNuocCu()) {
            throw new IllegalArgumentException(
                    "Chỉ số nước mới (" + dto.getNuocMoi()
                            + ") phải lớn hơn hoặc bằng chỉ số nước cũ (" + dto.getNuocCu() + ").");
        }
    }

    private String validateMaPhong(String maPhong) {
        if (maPhong == null || maPhong.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn mã phòng.");
        }
        return maPhong.trim();
    }

    private void validateKy(int thang, int nam) {
        if (thang < 1 || thang > 12) {
            throw new IllegalArgumentException("Tháng phải nằm trong khoảng từ 1 đến 12.");
        }
        if (nam < 2000) {
            throw new IllegalArgumentException("Năm phải từ 2000 trở lên.");
        }
    }

    private void requireAccessIfLoggedIn() {
        UserSession session = UserSession.getInstance();
        if (session.isLoggedIn()) {
            RoleGuard.requireModuleAccess(session, RoleGuard.Module.KHOAN_THU);
        }
    }
}

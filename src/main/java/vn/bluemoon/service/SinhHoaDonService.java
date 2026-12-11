package vn.bluemoon.service;

import vn.bluemoon.model.ChiSoDienNuocDTO;
import vn.bluemoon.model.ChiTietHoaDonItem;
import vn.bluemoon.model.HoGiaDinh;
import vn.bluemoon.model.HoaDonSummary;
import vn.bluemoon.model.KetQuaSinhHoaDonDTO;
import vn.bluemoon.model.KhoanThuHienHanhDTO;
import vn.bluemoon.model.LichSuDonGia;
import vn.bluemoon.model.Phong;
import vn.bluemoon.repository.ChiSoDienNuocRepository;
import vn.bluemoon.repository.DanhMucKhoanThuRepository;
import vn.bluemoon.repository.HoGiaDinhRepository;
import vn.bluemoon.repository.HoaDonRepository;
import vn.bluemoon.repository.LichSuDonGiaRepository;
import vn.bluemoon.repository.PhongRepository;
import vn.bluemoon.util.RoleGuard;
import vn.bluemoon.util.UserSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Nghiệp vụ tự động sinh hóa đơn hàng tháng từ chỉ số điện nước và bảng giá hiệu lực (FT-04).
 */
public class SinhHoaDonService {

    private final ChiSoDienNuocRepository chiSoRepository;
    private final DanhMucKhoanThuRepository danhMucRepository;
    private final LichSuDonGiaRepository lichSuDonGiaRepository;
    private final HoaDonRepository hoaDonRepository;
    private final PhongRepository phongRepository;
    private final HoGiaDinhRepository hoGiaDinhRepository;

    public SinhHoaDonService() {
        this(
                new ChiSoDienNuocRepository(),
                new DanhMucKhoanThuRepository(),
                new LichSuDonGiaRepository(),
                new HoaDonRepository(),
                new PhongRepository(),
                new HoGiaDinhRepository()
        );
    }

    public SinhHoaDonService(ChiSoDienNuocRepository chiSoRepository,
                             DanhMucKhoanThuRepository danhMucRepository,
                             LichSuDonGiaRepository lichSuDonGiaRepository,
                             HoaDonRepository hoaDonRepository,
                             PhongRepository phongRepository,
                             HoGiaDinhRepository hoGiaDinhRepository) {
        this.chiSoRepository = chiSoRepository;
        this.danhMucRepository = danhMucRepository;
        this.lichSuDonGiaRepository = lichSuDonGiaRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.phongRepository = phongRepository;
        this.hoGiaDinhRepository = hoGiaDinhRepository;
    }

    public KetQuaSinhHoaDonDTO sinhHoaDonChoPhong(String maPhong, int thang, int nam, LocalDate hanChot)
            throws SQLException {
        return sinhHoaDonChoPhong(maPhong, thang, nam, hanChot, null, Collections.emptyMap());
    }

    /**
     * Sinh hoặc cập nhật lại hóa đơn (khi đang ở trạng thái 'Chưa thanh toán') cho 1 phòng.
     *
     * @param maPhong               Mã phòng cần lập hóa đơn.
     * @param thang                 Tháng hóa đơn (1..12).
     * @param nam                   Năm hóa đơn (>= 2000).
     * @param hanChot               Hạn chót thanh toán (mặc định ngày 10 tháng kế tiếp nếu null).
     * @param ngayChotGia           Ngày mốc để lấy đơn giá trong LichSuDonGia (mặc định lấy NgayChot chỉ số hoặc cuối kỳ).
     * @param khoanTuNguyenTheoMa   Map MaKhoanThu -> Số tiền đóng góp tự nguyện (TU_NGUYEN) được chọn.
     */
    public KetQuaSinhHoaDonDTO sinhHoaDonChoPhong(
            String maPhong,
            int thang,
            int nam,
            LocalDate hanChot,
            LocalDate ngayChotGia,
            Map<Integer, BigDecimal> khoanTuNguyenTheoMa) throws SQLException {
        requireAccessIfLoggedIn();
        if (maPhong == null || maPhong.isBlank()) {
            throw new IllegalArgumentException("Mã phòng không được để trống.");
        }
        validateKy(thang, nam);
        validateVoluntaryAmounts(khoanTuNguyenTheoMa);

        String targetPhong = maPhong.trim();
        Phong phong = findPhongByMa(targetPhong);
        if (phong == null) {
            throw new IllegalArgumentException("Không tìm thấy phòng '" + targetPhong + "'.");
        }

        HoGiaDinh hoDangO = findActiveHouseholdByPhong(targetPhong);
        if (hoDangO == null) {
            throw new IllegalStateException(
                    "Phòng " + targetPhong + " hiện đang trống hoặc chưa có hộ gia đình trạng thái 'Đang ở'.");
        }

        LocalDate effectiveHanChot = (hanChot != null) ? hanChot : defaultHanChot(thang, nam);
        Map<Integer, BigDecimal> voluntaryMap = (khoanTuNguyenTheoMa != null)
                ? khoanTuNguyenTheoMa
                : Collections.emptyMap();

        return generateForHousehold(phong, hoDangO, thang, nam, effectiveHanChot, ngayChotGia, voluntaryMap);
    }

    public List<KetQuaSinhHoaDonDTO> sinhHoaDonHangLoat(int thang, int nam, LocalDate hanChot)
            throws SQLException {
        return sinhHoaDonHangLoat(thang, nam, hanChot, null, Collections.emptyMap());
    }

    /**
     * Sinh hóa đơn hàng loạt cho toàn bộ các phòng đang có hộ ở (TrangThaiHo = N'Đang ở') trong kỳ (Thang, Nam).
     * Bỏ qua phòng trống; ghi nhận chi tiết kết quả thành công/thất bại cho từng phòng mà không ngắt ngang lô.
     */
    public List<KetQuaSinhHoaDonDTO> sinhHoaDonHangLoat(
            int thang,
            int nam,
            LocalDate hanChot,
            LocalDate ngayChotGia,
            Map<Integer, BigDecimal> khoanTuNguyenTheoMa) throws SQLException {
        requireAccessIfLoggedIn();
        validateKy(thang, nam);
        validateVoluntaryAmounts(khoanTuNguyenTheoMa);

        LocalDate effectiveHanChot = (hanChot != null) ? hanChot : defaultHanChot(thang, nam);
        Map<Integer, BigDecimal> voluntaryMap = (khoanTuNguyenTheoMa != null)
                ? khoanTuNguyenTheoMa
                : Collections.emptyMap();

        List<Phong> allRooms = phongRepository.findAll();
        Map<String, HoGiaDinh> activeHoByPhong = buildActiveHouseholdMap();

        List<KetQuaSinhHoaDonDTO> results = new ArrayList<>();
        for (Phong phong : allRooms) {
            HoGiaDinh ho = activeHoByPhong.get(phong.getMaPhong());
            if (ho == null) {
                if ("Đang sử dụng".equals(phong.getTrangThai())) {
                    results.add(buildFailureResult(
                            0,
                            phong.getMaPhong(),
                            null,
                            thang,
                            nam,
                            effectiveHanChot,
                            "Phòng trạng thái 'Đang sử dụng' nhưng chưa có hộ 'Đang ở' — bỏ qua."
                    ));
                }
                continue;
            }
            results.add(generateSafeForHousehold(phong, ho, thang, nam, effectiveHanChot, ngayChotGia, voluntaryMap));
        }
        return results;
    }

    /**
     * Sinh hóa đơn hàng loạt theo danh sách mã phòng được chọn trên giao diện.
     */
    public List<KetQuaSinhHoaDonDTO> sinhHoaDonChoCacPhong(
            List<String> danhSachMaPhong,
            int thang,
            int nam,
            LocalDate hanChot,
            LocalDate ngayChotGia,
            Map<Integer, BigDecimal> khoanTuNguyenTheoMa) throws SQLException {
        requireAccessIfLoggedIn();
        if (danhSachMaPhong == null || danhSachMaPhong.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một phòng để sinh hóa đơn.");
        }
        validateKy(thang, nam);
        validateVoluntaryAmounts(khoanTuNguyenTheoMa);

        LocalDate effectiveHanChot = (hanChot != null) ? hanChot : defaultHanChot(thang, nam);
        Map<Integer, BigDecimal> voluntaryMap = (khoanTuNguyenTheoMa != null)
                ? khoanTuNguyenTheoMa
                : Collections.emptyMap();

        Map<String, Phong> phongMap = new HashMap<>();
        for (Phong p : phongRepository.findAll()) {
            phongMap.put(p.getMaPhong().toUpperCase(Locale.ROOT), p);
        }
        Map<String, HoGiaDinh> activeHoByPhong = buildActiveHouseholdMap();

        List<KetQuaSinhHoaDonDTO> results = new ArrayList<>();
        for (String rawMaPhong : danhSachMaPhong) {
            if (rawMaPhong == null || rawMaPhong.isBlank()) {
                continue;
            }
            String maPhong = rawMaPhong.trim();
            Phong phong = phongMap.get(maPhong.toUpperCase(Locale.ROOT));
            if (phong == null) {
                results.add(buildFailureResult(
                        0, maPhong, null, thang, nam, effectiveHanChot,
                        "Không tìm thấy phòng '" + maPhong + "'."
                ));
                continue;
            }
            HoGiaDinh ho = activeHoByPhong.get(phong.getMaPhong());
            if (ho == null) {
                results.add(buildFailureResult(
                        0, phong.getMaPhong(), null, thang, nam, effectiveHanChot,
                        "Phòng trống / chưa có hộ 'Đang ở' — bỏ qua."
                ));
                continue;
            }
            results.add(generateSafeForHousehold(phong, ho, thang, nam, effectiveHanChot, ngayChotGia, voluntaryMap));
        }
        return results;
    }

    private KetQuaSinhHoaDonDTO generateSafeForHousehold(
            Phong phong,
            HoGiaDinh ho,
            int thang,
            int nam,
            LocalDate hanChot,
            LocalDate ngayChotGia,
            Map<Integer, BigDecimal> voluntaryMap) {
        try {
            return generateForHousehold(phong, ho, thang, nam, hanChot, ngayChotGia, voluntaryMap);
        } catch (IllegalArgumentException | IllegalStateException | SQLException ex) {
            return buildFailureResult(
                    ho.getMaHo(),
                    phong.getMaPhong(),
                    ho.getTenChuHo(),
                    thang,
                    nam,
                    hanChot,
                    ex.getMessage()
            );
        }
    }

    private KetQuaSinhHoaDonDTO generateForHousehold(
            Phong phong,
            HoGiaDinh ho,
            int thang,
            int nam,
            LocalDate hanChot,
            LocalDate ngayChotGia,
            Map<Integer, BigDecimal> voluntaryMap) throws SQLException {

        String ky = String.format("%02d/%d", thang, nam);
        HoaDonSummary existing = hoaDonRepository.findByHoAndKy(ho.getMaHo(), thang, nam);
        boolean isUpdate = (existing != null);
        if (existing != null) {
            String status = existing.getTrangThai();
            if ("Đã thanh toán".equals(status) || "Thanh toán một phần".equals(status)) {
                throw new IllegalStateException(
                        "Phòng " + phong.getMaPhong() + " kỳ " + ky
                                + " đã có hóa đơn #" + existing.getMaHD()
                                + " ở trạng thái '" + status + "', không được phép ghi đè.");
            }
            if (!"Chưa thanh toán".equals(status)) {
                throw new IllegalStateException(
                        "Phòng " + phong.getMaPhong() + " kỳ " + ky
                                + " đang có hóa đơn #" + existing.getMaHD()
                                + " trạng thái '" + status + "', không thể sinh lại.");
            }
        }

        ChiSoDienNuocDTO chiSo = chiSoRepository.findByPhongAndKy(phong.getMaPhong(), thang, nam);

        LocalDate priceLookupDate = resolvePriceLookupDate(ngayChotGia, chiSo, thang, nam);
        List<KhoanThuHienHanhDTO> activeFees = danhMucRepository.findWithCurrentPrice(
                null, null, Boolean.TRUE, priceLookupDate);
        if (activeFees.isEmpty()) {
            throw new IllegalStateException("Chưa có khoản thu nào đang hoạt động để lập hóa đơn.");
        }
        Map<Integer, LichSuDonGia> effectivePriceMap = lichSuDonGiaRepository.findEffectivePricesOnDate(priceLookupDate);

        boolean hasChiSoFee = activeFees.stream()
                .anyMatch(f -> KhoanThuService.LOAI_CHI_SO.equalsIgnoreCase(f.getLoaiPhi()));
        if (hasChiSoFee && chiSo == null) {
            throw new IllegalStateException(
                    "Phòng " + phong.getMaPhong() + " chưa chốt chỉ số điện nước kỳ " + ky + ".");
        }

        List<ChiTietHoaDonItem> chiTietItems = new ArrayList<>();
        BigDecimal tongTien = BigDecimal.ZERO;

        for (KhoanThuHienHanhDTO fee : activeFees) {
            String loaiPhi = fee.getLoaiPhi() != null ? fee.getLoaiPhi().trim().toUpperCase(Locale.ROOT) : "";

            if (KhoanThuService.LOAI_TU_NGUYEN.equals(loaiPhi)) {
                if (!voluntaryMap.containsKey(fee.getMaKhoanThu())) {
                    continue;
                }
                BigDecimal amount = voluntaryMap.get(fee.getMaKhoanThu());
                if (amount == null) {
                    LichSuDonGia ls = effectivePriceMap.get(fee.getMaKhoanThu());
                    amount = (ls != null) ? ls.getDonGia() : fee.getDonGiaHienTai();
                }
                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                BigDecimal donGia = amount.setScale(2, RoundingMode.HALF_UP);
                ChiTietHoaDonItem item = buildDetailItem(fee, BigDecimal.ONE, donGia, donGia);
                chiTietItems.add(item);
                tongTien = tongTien.add(donGia);
                continue;
            }

            LichSuDonGia lichSu = effectivePriceMap.get(fee.getMaKhoanThu());
            BigDecimal donGiaApDung = (lichSu != null) ? lichSu.getDonGia() : fee.getDonGiaHienTai();
            if (donGiaApDung == null) {
                throw new IllegalStateException(
                        "Khoản thu '" + fee.getTenKhoanThu()
                                + "' chưa có đơn giá hiệu lực tại ngày " + priceLookupDate + ".");
            }
            donGiaApDung = donGiaApDung.setScale(2, RoundingMode.HALF_UP);

            BigDecimal soLuong = switch (loaiPhi) {
                case KhoanThuService.LOAI_CHI_SO -> resolveChiSoQuantity(fee, chiSo);
                case KhoanThuService.LOAI_DIEN_TICH -> {
                    if (phong.getDienTich() == null || phong.getDienTich().compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalStateException(
                                "Phòng " + phong.getMaPhong() + " chưa có diện tích hợp lệ (> 0).");
                    }
                    yield phong.getDienTich();
                }
                case KhoanThuService.LOAI_CO_DINH -> BigDecimal.ONE;
                default -> throw new IllegalStateException("Loại phí không được hỗ trợ: " + loaiPhi);
            };

            BigDecimal scaledQty = soLuong.setScale(3, RoundingMode.HALF_UP);
            BigDecimal thanhTien = scaledQty.multiply(donGiaApDung).setScale(2, RoundingMode.HALF_UP);
            ChiTietHoaDonItem item = buildDetailItem(fee, scaledQty, donGiaApDung, thanhTien);
            chiTietItems.add(item);
            tongTien = tongTien.add(thanhTien);
        }

        if (chiTietItems.isEmpty()) {
            throw new IllegalStateException("Không có khoản thu hợp lệ nào được áp dụng cho phòng " + phong.getMaPhong() + ".");
        }

        int maHD = hoaDonRepository.saveOrUpdateHoaDon(ho.getMaHo(), thang, nam, hanChot, chiTietItems);

        KetQuaSinhHoaDonDTO result = new KetQuaSinhHoaDonDTO();
        result.setMaHD(maHD);
        result.setMaHo(ho.getMaHo());
        result.setMaPhong(phong.getMaPhong());
        result.setTenChuHo(ho.getTenChuHo());
        result.setThang(thang);
        result.setNam(nam);
        result.setTongTien(tongTien.setScale(2, RoundingMode.HALF_UP));
        result.setTrangThaiHoaDon("Chưa thanh toán");
        result.setHanChot(hanChot);
        result.setThanhCong(true);
        result.setCapNhatLai(isUpdate);
        result.setThongBao(isUpdate
                ? "Đã cập nhật lại hóa đơn #" + maHD + " (Chưa thanh toán)."
                : "Đã sinh hóa đơn mới #" + maHD + ".");
        result.setChiTietList(chiTietItems);
        return result;
    }

    private ChiTietHoaDonItem buildDetailItem(
            KhoanThuHienHanhDTO fee, BigDecimal soLuong, BigDecimal donGiaApDung, BigDecimal thanhTien) {
        ChiTietHoaDonItem item = new ChiTietHoaDonItem();
        item.setMaKhoanThu(fee.getMaKhoanThu());
        item.setTenKhoanThu(fee.getTenKhoanThu());
        item.setDonViTinh(fee.getDonViTinh());
        item.setSoLuong(soLuong.setScale(3, RoundingMode.HALF_UP));
        item.setDonGiaApDung(donGiaApDung.setScale(2, RoundingMode.HALF_UP));
        item.setThanhTien(thanhTien.setScale(2, RoundingMode.HALF_UP));
        return item;
    }

    private BigDecimal resolveChiSoQuantity(KhoanThuHienHanhDTO fee, ChiSoDienNuocDTO chiSo) {
        String dvt = normalizeText(fee.getDonViTinh());
        String ten = normalizeText(fee.getTenKhoanThu());

        if (dvt.contains("kwh") || dvt.equals("kw") || dvt.contains("so dien") || ten.contains("dien")) {
            return BigDecimal.valueOf(chiSo.getSoDienTieuThu());
        }
        if (dvt.contains("m3") || dvt.contains("khoi") || ten.contains("nuoc")) {
            return BigDecimal.valueOf(chiSo.getSoNuocTieuThu());
        }
        throw new IllegalStateException(
                "Không thể phân biệt Điện/Nước cho khoản thu theo chỉ số '"
                        + fee.getTenKhoanThu() + "' (ĐVT: " + fee.getDonViTinh() + ").");
    }

    private LocalDate resolvePriceLookupDate(LocalDate ngayChotGia, ChiSoDienNuocDTO chiSo, int thang, int nam) {
        if (ngayChotGia != null) {
            return ngayChotGia;
        }
        if (chiSo != null && chiSo.getNgayChot() != null) {
            return chiSo.getNgayChot();
        }
        return YearMonth.of(nam, thang).atEndOfMonth();
    }

    private LocalDate defaultHanChot(int thang, int nam) {
        return LocalDate.of(nam, thang, 1).plusMonths(1).withDayOfMonth(10);
    }

    private Phong findPhongByMa(String maPhong) throws SQLException {
        for (Phong p : phongRepository.findAll()) {
            if (p.getMaPhong() != null && p.getMaPhong().equalsIgnoreCase(maPhong)) {
                return p;
            }
        }
        return null;
    }

    private HoGiaDinh findActiveHouseholdByPhong(String maPhong) throws SQLException {
        for (HoGiaDinh h : hoGiaDinhRepository.search(null, "Đang ở")) {
            if (h.getMaPhong() != null && h.getMaPhong().equalsIgnoreCase(maPhong)
                    && "Đang ở".equals(h.getTrangThaiHo())) {
                return h;
            }
        }
        return null;
    }

    private Map<String, HoGiaDinh> buildActiveHouseholdMap() throws SQLException {
        Map<String, HoGiaDinh> map = new HashMap<>();
        for (HoGiaDinh h : hoGiaDinhRepository.search(null, "Đang ở")) {
            if (h.getMaPhong() != null && "Đang ở".equals(h.getTrangThaiHo())) {
                map.putIfAbsent(h.getMaPhong(), h);
            }
        }
        return map;
    }

    private KetQuaSinhHoaDonDTO buildFailureResult(
            int maHo, String maPhong, String tenChuHo, int thang, int nam, LocalDate hanChot, String thongBao) {
        KetQuaSinhHoaDonDTO dto = new KetQuaSinhHoaDonDTO();
        dto.setMaHo(maHo);
        dto.setMaPhong(maPhong);
        dto.setTenChuHo(tenChuHo);
        dto.setThang(thang);
        dto.setNam(nam);
        dto.setHanChot(hanChot);
        dto.setTongTien(BigDecimal.ZERO);
        dto.setThanhCong(false);
        dto.setCapNhatLai(false);
        dto.setThongBao(thongBao);
        return dto;
    }

    private void validateKy(int thang, int nam) {
        if (thang < 1 || thang > 12) {
            throw new IllegalArgumentException("Tháng lập hóa đơn phải nằm trong khoảng từ 1 đến 12.");
        }
        if (nam < 2000) {
            throw new IllegalArgumentException("Năm lập hóa đơn phải từ 2000 trở lên.");
        }
    }

    private void validateVoluntaryAmounts(Map<Integer, BigDecimal> khoanTuNguyenTheoMa) {
        if (khoanTuNguyenTheoMa == null) {
            return;
        }
        for (Map.Entry<Integer, BigDecimal> entry : khoanTuNguyenTheoMa.entrySet()) {
            if (entry.getKey() == null || entry.getKey() <= 0) {
                throw new IllegalArgumentException("Mã khoản thu tự nguyện không hợp lệ.");
            }
            if (entry.getValue() != null && entry.getValue().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Số tiền đóng góp tự nguyện không được âm.");
            }
        }
    }

    private static String normalizeText(String input) {
        if (input == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFKD);
        return decomposed.replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private void requireAccessIfLoggedIn() {
        UserSession session = UserSession.getInstance();
        if (session.isLoggedIn()) {
            RoleGuard.requireModuleAccess(session, RoleGuard.Module.KHOAN_THU);
        }
    }
}

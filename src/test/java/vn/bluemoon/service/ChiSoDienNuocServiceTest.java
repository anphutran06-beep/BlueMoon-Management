package vn.bluemoon.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.bluemoon.model.ChiSoDienNuocDTO;
import vn.bluemoon.repository.ChiSoDienNuocRepository;
import vn.bluemoon.repository.PhongRepository;
import vn.bluemoon.util.UserSession;

import static org.junit.jupiter.api.Assertions.*;

class ChiSoDienNuocServiceTest {
    private ChiSoDienNuocService service;

    @BeforeEach
    void setUp() {
        UserSession.getInstance().clearSession();
        service = new ChiSoDienNuocService(new ChiSoRepositoryFake(), new PhongRepository());
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().clearSession();
    }

    @Test
    void validateAcceptsNonDecreasingMeters() {
        assertDoesNotThrow(() -> service.validateChiSo(validReading()));
    }

    @Test
    void validateRejectsNullReading() {
        assertThrows(IllegalArgumentException.class, () -> service.validateChiSo(null));
    }

    @Test
    void validateRejectsInvalidMonth() {
        ChiSoDienNuocDTO dto = validReading();
        dto.setThang(13);
        assertThrows(IllegalArgumentException.class, () -> service.validateChiSo(dto));
    }

    @Test
    void validateRejectsYearBefore2000() {
        ChiSoDienNuocDTO dto = validReading();
        dto.setNam(1999);
        assertThrows(IllegalArgumentException.class, () -> service.validateChiSo(dto));
    }

    @Test
    void validateRejectsDecreasingElectricityIndex() {
        ChiSoDienNuocDTO dto = validReading();
        dto.setDienMoi(99);
        assertThrows(IllegalArgumentException.class, () -> service.validateChiSo(dto));
    }

    @Test
    void validateRejectsDecreasingWaterIndex() {
        ChiSoDienNuocDTO dto = validReading();
        dto.setNuocMoi(49);
        assertThrows(IllegalArgumentException.class, () -> service.validateChiSo(dto));
    }

    private ChiSoDienNuocDTO validReading() {
        ChiSoDienNuocDTO dto = new ChiSoDienNuocDTO();
        dto.setMaPhong("P101");
        dto.setThang(12);
        dto.setNam(2026);
        dto.setDienCu(100);
        dto.setDienMoi(150);
        dto.setNuocCu(50);
        dto.setNuocMoi(70);
        return dto;
    }

    private static class ChiSoRepositoryFake extends ChiSoDienNuocRepository {
    }
}

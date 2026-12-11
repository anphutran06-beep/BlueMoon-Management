package vn.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity ánh xạ bảng LichSuDonGia trong CSDL (FT-02).
 */
public class LichSuDonGia {
    private int maLichSu;
    private int maKhoanThu;
    private BigDecimal donGia;
    private LocalDate ngayApDung;
    private LocalDate ngayKetThuc;

    public LichSuDonGia() {
    }

    public LichSuDonGia(int maLichSu, int maKhoanThu, BigDecimal donGia,
                        LocalDate ngayApDung, LocalDate ngayKetThuc) {
        this.maLichSu = maLichSu;
        this.maKhoanThu = maKhoanThu;
        this.donGia = donGia;
        this.ngayApDung = ngayApDung;
        this.ngayKetThuc = ngayKetThuc;
    }

    public int getMaLichSu() {
        return maLichSu;
    }

    public void setMaLichSu(int maLichSu) {
        this.maLichSu = maLichSu;
    }

    public int getMaKhoanThu() {
        return maKhoanThu;
    }

    public void setMaKhoanThu(int maKhoanThu) {
        this.maKhoanThu = maKhoanThu;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public LocalDate getNgayApDung() {
        return ngayApDung;
    }

    public void setNgayApDung(LocalDate ngayApDung) {
        this.ngayApDung = ngayApDung;
    }

    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }
}

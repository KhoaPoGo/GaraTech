package entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Chi tiết dịch vụ thi công của một Phiếu tiếp nhận - sửa chữa.
 * Bảng ChiTietDichVu (khóa chính: maPhieu, maDichVu).
 * Hỗ trợ phân công kỹ thuật viên và theo dõi trạng thái riêng cho từng dịch vụ.
 */
public class ChiTietDichVu {
    private PhieuTiepNhanSuaChua phieuSuaChua;
    private DichVu dichVu;
    private NhanVien nhanVienKyThuat;
    private int soLuong = 1;
    private double donGiaThucHien;
    private String trangThai = "CHO_SUA";
    private LocalDateTime thoiGianBatDau;
    private LocalDateTime thoiGianHoanThanh;
    private String ghiChu;

    public ChiTietDichVu() {
    }

    public ChiTietDichVu(PhieuTiepNhanSuaChua phieuSuaChua) {
        this.phieuSuaChua = phieuSuaChua;
    }

    public ChiTietDichVu(PhieuTiepNhanSuaChua phieuSuaChua, DichVu dichVu, int soLuong, double donGiaThucHien, String ghiChu) {
        setPhieuSuaChua(phieuSuaChua);
        setDichVu(dichVu);
        setSoLuong(soLuong);
        setDonGiaThucHien(donGiaThucHien);
        setGhiChu(ghiChu);
    }

    public PhieuTiepNhanSuaChua getPhieuSuaChua() {
        return phieuSuaChua;
    }

    public void setPhieuSuaChua(PhieuTiepNhanSuaChua phieuSuaChua) {
        this.phieuSuaChua = phieuSuaChua;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        if (dichVu == null) throw new IllegalArgumentException("Dịch vụ không được để trống.");
        this.dichVu = dichVu;
    }

    public NhanVien getNhanVienKyThuat() {
        return nhanVienKyThuat;
    }

    public void setNhanVienKyThuat(NhanVien nhanVienKyThuat) {
        this.nhanVienKyThuat = nhanVienKyThuat;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng dịch vụ phải lớn hơn 0.");
        this.soLuong = soLuong;
    }

    public double getDonGiaThucHien() {
        return donGiaThucHien;
    }

    public void setDonGiaThucHien(double donGiaThucHien) {
        if (donGiaThucHien < 0) throw new IllegalArgumentException("Đơn giá thực hiện không được âm.");
        this.donGiaThucHien = donGiaThucHien;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = (trangThai == null || trangThai.isBlank()) ? "CHO_SUA" : trangThai.trim();
    }

    public String getTrangThaiHienThi() {
        if (trangThai == null) return "Chờ sửa chữa";
        return switch (trangThai.toUpperCase()) {
            case "DANG_SUA" -> "Đang sửa chữa";
            case "CHO_LINH_KIEN" -> "Chờ linh kiện";
            case "HOAN_TAT" -> "Hoàn thành";
            default -> "Chờ sửa chữa";
        };
    }

    public LocalDateTime getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
    }

    public LocalDateTime getThoiGianHoanThanh() {
        return thoiGianHoanThanh;
    }

    public void setThoiGianHoanThanh(LocalDateTime thoiGianHoanThanh) {
        this.thoiGianHoanThanh = thoiGianHoanThanh;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    /**
     * Tính thành tiền = soLuong * donGiaThucHien
     */
    public double tinhThanhTien() {
        return soLuong * donGiaThucHien;
    }

    public double getThanhTien() {
        return tinhThanhTien();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietDichVu that = (ChiTietDichVu) o;
        return Objects.equals(phieuSuaChua != null ? phieuSuaChua.getMaPhieu() : null,
                              that.phieuSuaChua != null ? that.phieuSuaChua.getMaPhieu() : null) &&
               Objects.equals(dichVu != null ? dichVu.getMaDichVu() : null,
                              that.dichVu != null ? that.dichVu.getMaDichVu() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phieuSuaChua != null ? phieuSuaChua.getMaPhieu() : null,
                            dichVu != null ? dichVu.getMaDichVu() : null);
    }

    @Override
    public String toString() {
        return "ChiTietDichVu{" +
                "maPhieu=" + (phieuSuaChua != null ? phieuSuaChua.getMaPhieu() : "null") +
                ", dichVu=" + (dichVu != null ? dichVu.getTenDichVu() : "null") +
                ", soLuong=" + soLuong +
                ", donGiaThucHien=" + donGiaThucHien +
                ", thanhTien=" + tinhThanhTien() +
                '}';
    }
}

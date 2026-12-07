package dao;

import connectDB.ConnectDB;
import util.IdGenerator;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class PhieuNhapKhoDao {
    public record DongNhap(String maPhuTung, int soLuong, BigDecimal donGia) {
        public DongNhap {
            if (soLuong <= 0 || donGia == null || donGia.scale() > 0 || donGia.signum() < 0) {
                throw new IllegalArgumentException("Số lượng hoặc đơn giá nhập không hợp lệ.");
            }
        }

        public BigDecimal thanhTien() {
            return donGia.multiply(BigDecimal.valueOf(soLuong));
        }
    }

    public String luu(String maNCC, String maNV, String ghiChu, List<DongNhap> chiTiet) throws SQLException {
        if (chiTiet.isEmpty() || maNV == null || maNV.isBlank()) {
            throw new IllegalArgumentException("Cần có nhân viên lập phiếu và ít nhất một phụ tùng.");
        }
        BigDecimal tong = chiTiet.stream().map(DongNhap::thanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        return ConnectDB.inTransaction(c -> {
            String ma = IdGenerator.next(c, IdGenerator.Kind.PHIEU_NHAP_KHO);
            try (PreparedStatement phieu = c.prepareStatement("""
                    INSERT INTO PhieuNhapKho(maPhieuNhap, maNCC, maNVKho, tongGiaTri, ghiChu)
                    VALUES (?, ?, ?, ?, ?)
                    """)) {
                phieu.setString(1, ma);
                phieu.setString(2, maNCC);
                phieu.setString(3, maNV);
                phieu.setBigDecimal(4, tong);
                phieu.setNString(5, ghiChu);
                phieu.executeUpdate();
            }
            try (PreparedStatement dong = c.prepareStatement("""
                    INSERT INTO ChiTietNhapKho(maPhieuNhap, maPhuTung, soLuongNhap, donGiaNhap)
                    VALUES (?, ?, ?, ?)
                    """);
                 PreparedStatement ton = c.prepareStatement("""
                    UPDATE PhuTung SET soLuongTon = soLuongTon + ?, donGiaNhap = ? WHERE trangThaiKinhDoanh=0 AND maPhuTung = ?
                    """)) {
                for (DongNhap item : chiTiet) {
                    dong.setString(1, ma);
                    dong.setString(2, item.maPhuTung());
                    dong.setInt(3, item.soLuong());
                    dong.setBigDecimal(4, item.donGia());
                    dong.executeUpdate();
                    ton.setInt(1, item.soLuong());
                    ton.setBigDecimal(2, item.donGia());
                    ton.setString(3, item.maPhuTung());
                    if (ton.executeUpdate() != 1) throw new SQLException("Không cập nhật được tồn kho.");
                }
            }
            return ma;
        });
    }
}

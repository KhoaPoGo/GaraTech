package dao;

import connectDB.ConnectDB;
import entity.NhanVien;
import enums.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng NhanVien (màn Dịch vụ & nhân sự của quản lý). */
public class NhanVienDao {
    private static final String BASE_COLS = "maNV, hoTen, soDienThoai, email, diaChi, vaiTro, heSoLuong, luongCoBan, dangLam";

    private static boolean hasChuyenNganh(Connection c) {
        try (PreparedStatement ps = c.prepareStatement("SELECT COL_LENGTH('NhanVien', 'chuyenNganh')");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getObject(1) != null;
        } catch (SQLException ignored) {
            return false;
        }
    }

    private static String cols(boolean withSpec) {
        return withSpec ? BASE_COLS + ", chuyenNganh" : BASE_COLS;
    }

    private static NhanVien map(ResultSet rs, boolean withSpec) throws SQLException {
        NhanVien nv = new NhanVien(rs.getString("maNV"), rs.getString("hoTen"), rs.getString("soDienThoai"),
                rs.getString("email"), rs.getString("diaChi"), rs.getString("vaiTro"),
                rs.getBigDecimal("heSoLuong").doubleValue(), rs.getInt("luongCoBan"), rs.getBoolean("dangLam"));
        if (withSpec) {
            nv.setChuyenNganh(rs.getString("chuyenNganh"));
        }
        return nv;
    }

    public List<NhanVien> findAll() throws SQLException {
        List<NhanVien> out = new ArrayList<>();
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSpec = hasChuyenNganh(c);
            try (PreparedStatement ps = c.prepareStatement("SELECT " + cols(withSpec) + " FROM NhanVien ORDER BY maNV");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs, withSpec));
            }
        }
        return out;
    }

    /** DTO KTV kèm số phiếu chưa hoàn tất đang phụ trách (dùng cho ComboBox chọn KTV). */
    public record KtvWithLoad(NhanVien nhanVien, int soPhieuDangXuLy) {
        public String chuyenNganhHienThi() {
            String cn = nhanVien.getChuyenNganh();
            return (cn == null || cn.isBlank()) ? "Tổng hợp" : cn.trim();
        }

        public String formatComboText() {
            String loadText = soPhieuDangXuLy <= 0
                    ? "Rảnh - 0 xe"
                    : "Đang xử lý " + soPhieuDangXuLy + " xe";
            return nhanVien.getMaNV() + " - " + nhanVien.getHoTen()
                    + " · Chuyên: " + chuyenNganhHienThi()
                    + " (" + loadText + ")";
        }
    }

    public List<NhanVien> findKyThuatVien() throws SQLException {
        List<NhanVien> out = new ArrayList<>();
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSpec = hasChuyenNganh(c);
            String sql = "SELECT " + cols(withSpec) + " FROM NhanVien WHERE vaiTro = N'Kỹ thuật viên' AND dangLam = 1 ORDER BY hoTen";
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs, withSpec));
            }
        }
        return out;
    }

    private static boolean hasServiceKtvColumn(Connection c) {
        try (PreparedStatement ps = c.prepareStatement("SELECT COL_LENGTH('ChiTietDichVu', 'maNVKyThuat')");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getObject(1) != null;
        } catch (SQLException ignored) {
            return false;
        }
    }

    /**
     * Lấy danh sách KTV đang làm việc kèm chuyên ngành và số lượng xe đang phụ trách
     * (gồm cả phiếu chính và dịch vụ lẻ trên các xe khác), sắp xếp tăng dần theo tải công việc.
     */
    public List<KtvWithLoad> findKyThuatVienKemTai() throws SQLException {
        List<KtvWithLoad> out = new ArrayList<>();
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSpec = hasChuyenNganh(c);
            boolean withSvcKtv = hasServiceKtvColumn(c);
            String specCol = withSpec ? ", nv.chuyenNganh" : "";
            String countExpr = withSvcKtv
                    ? "(SELECT COUNT(DISTINCT p.maPhieu) FROM PhieuTiepNhanSuaChua p "
                        + "WHERE p.trangThai NOT IN ('HOAN_TAT', 'DA_HUY') "
                        + "AND (p.maNVKyThuat = nv.maNV "
                        + "OR EXISTS (SELECT 1 FROM ChiTietDichVu d WHERE d.maPhieu = p.maPhieu AND d.maNVKyThuat = nv.maNV AND d.trangThai <> 'HOAN_TAT')))"
                    : "(SELECT COUNT(*) FROM PhieuTiepNhanSuaChua p WHERE p.maNVKyThuat = nv.maNV AND p.trangThai NOT IN ('HOAN_TAT', 'DA_HUY'))";
            String sql = "SELECT nv.maNV, nv.hoTen, nv.soDienThoai, nv.email, nv.diaChi, "
                    + "nv.vaiTro, nv.heSoLuong, nv.luongCoBan, nv.dangLam" + specCol + ", "
                    + countExpr + " AS soPhieuDangXuLy "
                    + "FROM NhanVien nv "
                    + "WHERE nv.vaiTro = N'Kỹ thuật viên' AND nv.dangLam = 1 "
                    + "ORDER BY soPhieuDangXuLy ASC, nv.hoTen ASC";
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new KtvWithLoad(map(rs, withSpec), rs.getInt("soPhieuDangXuLy")));
                }
            }
        }
        return out;
    }

    public NhanVien findById(String maNV) throws SQLException {
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSpec = hasChuyenNganh(c);
            try (PreparedStatement ps = c.prepareStatement("SELECT " + cols(withSpec) + " FROM NhanVien WHERE maNV = ?")) {
                ps.setString(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs, withSpec) : null;
                }
            }
        }
    }

    /** Đã có nhân viên khác (khác maNV) dùng số điện thoại / email này chưa. */
    public String findDuplicate(String sdt, String email, String exceptMaNV) throws SQLException {
        String sql = "SELECT soDienThoai, email FROM NhanVien WHERE maNV <> ? AND (soDienThoai = ? OR LOWER(email) = LOWER(?))";
        try (Connection c = ConnectDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, exceptMaNV == null ? "" : exceptMaNV);
            ps.setString(2, sdt);
            ps.setString(3, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return sdt.equals(rs.getString("soDienThoai")) ? "Số điện thoại " + sdt : "Email " + email;
            }
        }
    }

    public void insert(Connection c, NhanVien n) throws SQLException {
        boolean withSpec = hasChuyenNganh(c);
        String sql = withSpec
                ? "INSERT INTO NhanVien(" + cols(true) + ") VALUES (?,?,?,?,?,?,?,?,?,?)"
                : "INSERT INTO NhanVien(" + cols(false) + ") VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getMaNV());
            ps.setNString(2, n.getHoTen());
            ps.setString(3, n.getSoDienThoai());
            ps.setString(4, n.getEmail());
            ps.setNString(5, n.getDiaChi());
            ps.setNString(6, n.getVaiTro());
            ps.setBigDecimal(7, java.math.BigDecimal.valueOf(n.getHeSoLuong()));
            ps.setInt(8, n.getLuongCoBan());
            ps.setBoolean(9, n.isDangLam());
            if (withSpec) {
                if (n.getChuyenNganh() == null || n.getChuyenNganh().isBlank()) {
                    ps.setNull(10, java.sql.Types.NVARCHAR);
                } else {
                    ps.setNString(10, n.getChuyenNganh().trim());
                }
            }
            ps.executeUpdate();
        }
    }

    /** Sửa thông tin (không đổi mã, không đổi trạng thái làm việc). */
    public int update(NhanVien n) throws SQLException {
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSpec = hasChuyenNganh(c);
            String sql = withSpec
                    ? "UPDATE NhanVien SET hoTen=?, soDienThoai=?, email=?, diaChi=?, vaiTro=?, heSoLuong=?, luongCoBan=?, chuyenNganh=? WHERE maNV=?"
                    : "UPDATE NhanVien SET hoTen=?, soDienThoai=?, email=?, diaChi=?, vaiTro=?, heSoLuong=?, luongCoBan=? WHERE maNV=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setNString(1, n.getHoTen());
                ps.setString(2, n.getSoDienThoai());
                ps.setString(3, n.getEmail());
                ps.setNString(4, n.getDiaChi());
                ps.setNString(5, n.getVaiTro());
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(n.getHeSoLuong()));
                ps.setInt(7, n.getLuongCoBan());
                if (withSpec) {
                    if (n.getChuyenNganh() == null || n.getChuyenNganh().isBlank()) {
                        ps.setNull(8, java.sql.Types.NVARCHAR);
                    } else {
                        ps.setNString(8, n.getChuyenNganh().trim());
                    }
                    ps.setString(9, n.getMaNV());
                } else {
                    ps.setString(8, n.getMaNV());
                }
                return ps.executeUpdate();
            }
        }
    }

    public int setDangLam(String maNV, boolean dangLam) throws SQLException {
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE NhanVien SET dangLam=? WHERE maNV=?")) {
            ps.setBoolean(1, dangLam);
            ps.setString(2, maNV);
            return ps.executeUpdate();
        }
    }

    /** Số phiếu thống nhất chưa hoàn tất/hủy đang gắn kỹ thuật viên này (chính hoặc theo dịch vụ). */
    public int demPhieuDangGiao(String maKTV) throws SQLException {
        try (Connection c = ConnectDB.getConnection()) {
            boolean withSvcKtv = hasServiceKtvColumn(c);
            String sql = withSvcKtv
                    ? "SELECT COUNT(DISTINCT p.maPhieu) FROM PhieuTiepNhanSuaChua p "
                        + "WHERE p.trangThai NOT IN ('HOAN_TAT', 'DA_HUY') "
                        + "AND (p.maNVKyThuat = ? OR EXISTS (SELECT 1 FROM ChiTietDichVu d WHERE d.maPhieu = p.maPhieu AND d.maNVKyThuat = ? AND d.trangThai <> 'HOAN_TAT'))"
                    : "SELECT COUNT(*) FROM PhieuTiepNhanSuaChua WHERE maNVKyThuat = ? AND trangThai NOT IN ('HOAN_TAT', 'DA_HUY')";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, maKTV);
                if (withSvcKtv) ps.setString(2, maKTV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }
}

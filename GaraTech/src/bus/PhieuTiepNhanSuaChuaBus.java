package bus;

import dao.DichVuDao;
import dao.KhachHangDao;
import dao.NhanVienDao;
import dao.NhanVienDao.KtvWithLoad;
import dao.PhieuTiepNhanSuaChuaDao;
import dao.PhieuTiepNhanSuaChuaDao.PhieuTiepNhanSuaChuaRow;
import dao.PhuTungDao;
import dao.TiepNhanDashboardDao;
import dao.TiepNhanDashboardDao.DashboardData;
import dao.XeDao;
import entity.ChiTietDichVu;
import entity.ChiTietLinhKien;
import entity.DichVu;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuTiepNhanSuaChua;
import entity.PhuTung;
import entity.Xe;
import enums.TrangThaiPhieu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Tầng Service/BUS điều phối toàn bộ nghiệp vụ Phiếu Tiếp Nhận - Sửa Chữa (PhieuTiepNhanSuaChua).
 * Thực hiện kiểm tra ràng buộc nghiệp vụ, bảo vệ tính toàn vẹn và chống gian lận.
 */
public class PhieuTiepNhanSuaChuaBus {

    private final PhieuTiepNhanSuaChuaDao phieuDao = new PhieuTiepNhanSuaChuaDao();
    private final DichVuDao dichVuDao = new DichVuDao();
    private final PhuTungDao phuTungDao = new PhuTungDao();
    private final NhanVienDao nhanVienDao = new NhanVienDao();
    private final TiepNhanDashboardDao dashboardDao = new TiepNhanDashboardDao();

    public record TiepNhanInput(
            String maKH,
            String bienSo,
            String maNVTiepNhan,
            String maNVKyThuat,
            float soKmTiepNhan,
            float mucNhienLieu,
            String yeuCauBanDau,
            String tinhTrangXe,
            LocalDateTime thoiGianTiepNhan,
            LocalDateTime thoiGianHenTra
    ) {}

    public record ChiPhiSummary(
            double tienDichVu,
            double tienLinhKien,
            double tongCong
    ) {}

    public record CapNhatThongTinInput(
            String maPhieu,
            String maNVKyThuat,
            float soKmTiepNhan,
            float mucNhienLieu,
            String yeuCauBanDau,
            String tinhTrangXe,
            LocalDateTime thoiGianHenTra,
            String ghiChuKyThuat
    ) {}

    // ─────────────────────────────────────────────────────────────────────────
    // 1. TẠO PHIẾU TIẾP NHẬN BAN ĐẦU (Mặc định DANG_KIEM_TRA; hoặc CHO_SUA nếu bỏ qua kiểm tra)
    // ─────────────────────────────────────────────────────────────────────────
    public String kiemTraXeDangTaiXuong(String bienSo) {
        if (bienSo == null || bienSo.isBlank()) return null;
        try {
            return phieuDao.findActivePhieuByBienSo(bienSo.trim());
        } catch (SQLException e) {
            return null;
        }
    }

    public String taoPhieuTiepNhan(TiepNhanInput in, List<ChiTietDichVu> dsDichVuDuKien) throws Exception {
        return taoPhieuTiepNhan(in, dsDichVuDuKien, false);
    }

    public String taoPhieuTiepNhan(TiepNhanInput in, List<ChiTietDichVu> dsDichVuDuKien, boolean boQuaKiemTra) throws Exception {
        validateTiepNhanInput(in);

        // 1. Kiểm tra Khách hàng
        KhachHang kh = KhachHangDao.findById(in.maKH());
        if (kh == null) {
            throw new BusinessException("Khách hàng không tồn tại trong hệ thống.");
        }

        // 2. Kiểm tra Xe và quyền sở hữu
        Xe xe = XeDao.findByPlate(in.bienSo());
        if (xe == null) {
            throw new BusinessException("Xe mang biển số " + in.bienSo() + " không tồn tại.");
        }
        if (xe.getKhachHang() == null || !xe.getKhachHang().getMaKH().equals(kh.getMaKH())) {
            throw new BusinessException("Xe " + in.bienSo() + " không thuộc sở hữu của khách hàng " + kh.getHoTen() + ".");
        }

        // 3. Chặn tạo trùng phiếu cho cùng một xe đang xử lý tại xưởng
        String phieuDangMo = phieuDao.findActivePhieuByBienSo(xe.getBienSo());
        if (phieuDangMo != null) {
            throw new BusinessException(String.format(
                    "Xe mang biển số %s đang có phiếu %s chưa hoàn tất tại xưởng. Không thể lập phiếu tiếp nhận trùng.",
                    xe.getBienSo(), phieuDangMo));
        }

        // 4. Kiểm tra số ODO
        if (in.soKmTiepNhan() < xe.getSoKmHienTai()) {
            throw new BusinessException(String.format(
                    "Số km tiếp nhận (%,.0f km) không được nhỏ hơn số km hiện tại của xe (%,.0f km).",
                    in.soKmTiepNhan(), xe.getSoKmHienTai()));
        }

        // 5. Kiểm tra KTV chính không trùng TNV
        if (in.maNVKyThuat() != null && !in.maNVKyThuat().isBlank() && in.maNVKyThuat().equals(in.maNVTiepNhan())) {
            throw new BusinessException("Kỹ thuật viên chính phụ trách phải khác với nhân viên tiếp nhận.");
        }

        if (boQuaKiemTra) {
            if (dsDichVuDuKien == null || dsDichVuDuKien.isEmpty()) {
                throw new BusinessException("Khi bỏ qua bước kiểm tra, vui lòng chọn ít nhất 1 dịch vụ đã chốt với khách.");
            }
            if (in.maNVKyThuat() == null || in.maNVKyThuat().isBlank()) {
                throw new BusinessException("Khi chuyển thẳng Chờ sửa chữa, vui lòng phân công Kỹ thuật viên phụ trách.");
            }
        }

        PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua();
        phieu.setXeRaw(xe);

        NhanVien tnv = new NhanVien();
        tnv.setMaNV(in.maNVTiepNhan());
        phieu.setNhanVienTiepNhanRaw(tnv);

        if (in.maNVKyThuat() != null && !in.maNVKyThuat().isBlank()) {
            NhanVien ktv = new NhanVien();
            ktv.setMaNV(in.maNVKyThuat().trim());
            phieu.setNhanVienKyThuatRaw(ktv);
        }

        phieu.setNgayGioTiepNhan(in.thoiGianTiepNhan() != null ? in.thoiGianTiepNhan() : LocalDateTime.now());
        phieu.setThoiGianHenTra(in.thoiGianHenTra());
        phieu.setYeuCauBanDau(in.yeuCauBanDau().trim());
        phieu.setTinhTrangXe(in.tinhTrangXe() != null ? in.tinhTrangXe().trim() : "");
        phieu.setSoKmTiepNhan(in.soKmTiepNhan());
        phieu.setMucNhienLieu(in.mucNhienLieu());
        phieu.setTrangThaiRaw(boQuaKiemTra ? TrangThaiPhieu.CHO_SUA : TrangThaiPhieu.DANG_KIEM_TRA);

        if (dsDichVuDuKien != null) {
            phieu.setChiTietDichVu(dsDichVuDuKien);
        }

        return phieuDao.insert(phieu);
    }

    /**
     * Chỉnh sửa thông tin chung của phiếu tiếp nhận (khi chưa hoàn tất).
     * Cho phép điều phối lại KTV, cập nhật ODO, nhiên liệu, yêu cầu, hiện trạng, hẹn trả, ghi chú.
     */
    public void capNhatThongTinPhieu(CapNhatThongTinInput in) throws Exception {
        if (in.maPhieu() == null || in.maPhieu().isBlank()) {
            throw new BusinessException("Mã phiếu không hợp lệ.");
        }
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(in.maPhieu());
        if (phieu == null) {
            throw new BusinessException("Không tìm thấy phiếu " + in.maPhieu());
        }
        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " và bị khóa, không được chỉnh sửa.");
        }
        if (in.soKmTiepNhan() < 0) {
            throw new BusinessException("Số km tiếp nhận không hợp lệ.");
        }
        if (in.mucNhienLieu() < 0 || in.mucNhienLieu() > 1.0f) {
            throw new BusinessException("Mức nhiên liệu không hợp lệ (từ 0% đến 100%).");
        }
        if (in.yeuCauBanDau() == null || in.yeuCauBanDau().isBlank()) {
            throw new BusinessException("Yêu cầu ban đầu của khách không được để trống.");
        }

        // Kiểm tra KTV chính không được trùng với NV tiếp nhận
        if (in.maNVKyThuat() != null && !in.maNVKyThuat().isBlank() &&
            phieu.getNhanVienTiepNhan() != null &&
            in.maNVKyThuat().trim().equalsIgnoreCase(phieu.getNhanVienTiepNhan().getMaNV())) {
            throw new BusinessException("Kỹ thuật viên phụ trách không được trùng với nhân viên tiếp nhận phiếu.");
        }

        boolean ok = phieuDao.updateThongTinChung(
                in.maPhieu(),
                in.maNVKyThuat(),
                in.soKmTiepNhan(),
                in.mucNhienLieu(),
                in.yeuCauBanDau(),
                in.tinhTrangXe(),
                in.thoiGianHenTra(),
                in.ghiChuKyThuat()
        );
        if (!ok) {
            throw new BusinessException("Không thể cập nhật phiếu tiếp nhận. Vui lòng kiểm tra lại trạng thái phiếu.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. CHUYỂN TRẠNG THÁI PHIẾU (Kiểm tra điều kiện & chống gian lận)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * KTV hoàn tất kiểm tra xe & gửi đề xuất báo giá cho Tiếp nhận viên: DANG_KIEM_TRA -> CHO_BAO_GIA.
     */
    public void guiBaoGiaKiemTra(String maPhieu, String maKTV, String ketLuanKiemTra) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.DANG_KIEM_TRA) {
            throw new BusinessException("Chỉ phiếu đang ở trạng thái 'Đang kiểm tra' mới có thể gửi báo giá.");
        }
        boolean coDichVu = phieu.getChiTietDichVu() != null && !phieu.getChiTietDichVu().isEmpty();
        boolean coLinhKien = phieu.getChiTietLinhKien() != null && !phieu.getChiTietLinhKien().isEmpty();
        boolean coKetLuan = ketLuanKiemTra != null && !ketLuanKiemTra.isBlank();
        if (!coDichVu && !coLinhKien && !coKetLuan) {
            throw new BusinessException("Vui lòng nhập kết luận kiểm tra hoặc thêm ít nhất 1 dịch vụ/linh kiện đề xuất trước khi gửi báo giá.");
        }

        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.CHO_BAO_GIA, maKTV, ketLuanKiemTra);
    }

    /**
     * Khách hàng đồng ý báo giá -> chuyển phiếu sang Chờ sửa chữa: CHO_BAO_GIA -> CHO_SUA.
     */
    public void duyetBaoGia(String maPhieu) throws Exception {
        duyetBaoGia(maPhieu, null);
    }

    /**
     * Khách hàng đồng ý báo giá & phân công KTV (kèm ghi chú cho thợ nếu có): CHO_BAO_GIA -> CHO_SUA.
     */
    public void duyetBaoGia(String maPhieu, String ghiChuChoTho) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.CHO_BAO_GIA) {
            throw new BusinessException("Chỉ phiếu đang ở trạng thái 'Chờ xác nhận báo giá' mới có thể duyệt báo giá.");
        }
        boolean coDichVu = phieu.getChiTietDichVu() != null && !phieu.getChiTietDichVu().isEmpty();
        boolean coLinhKien = phieu.getChiTietLinhKien() != null && !phieu.getChiTietLinhKien().isEmpty();
        if (!coDichVu && !coLinhKien) {
            throw new BusinessException("Báo giá chưa có dịch vụ hoặc linh kiện nào. Vui lòng thêm hạng mục trước khi xác nhận.");
        }
        boolean coKtvChinh = phieu.getNhanVienKyThuat() != null && phieu.getNhanVienKyThuat().getMaNV() != null
                && !phieu.getNhanVienKyThuat().getMaNV().isBlank();
        boolean tatCaDvCoKtv = coDichVu && phieu.getChiTietDichVu().stream()
                .allMatch(ct -> ct.getNhanVienKyThuat() != null && ct.getNhanVienKyThuat().getMaNV() != null
                        && !ct.getNhanVienKyThuat().getMaNV().isBlank());
        if (!coKtvChinh && !tatCaDvCoKtv) {
            throw new BusinessException("Vui lòng phân công Kỹ thuật viên phụ trách trước khi duyệt sang Chờ sửa chữa.");
        }

        String ghiChu = (ghiChuChoTho != null && !ghiChuChoTho.isBlank()) ? ghiChuChoTho.trim() : null;
        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.CHO_SUA, null, ghiChu);
    }

    /**
     * Yêu cầu KTV kiểm tra lại xe: CHO_BAO_GIA -> DANG_KIEM_TRA.
     */
    public void yeuCauKiemTraLai(String maPhieu, String ghiChu) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.CHO_BAO_GIA) {
            throw new BusinessException("Chỉ phiếu ở trạng thái 'Chờ xác nhận báo giá' mới có thể trả về kiểm tra lại.");
        }

        String note = phieu.getGhiChuKyThuat();
        if (ghiChu != null && !ghiChu.isBlank()) {
            note = (note != null && !note.isBlank() ? note.trim() + "\n" : "")
                    + "[Yêu cầu kiểm tra lại]: " + ghiChu.trim();
            if (note.length() > 500) note = note.substring(0, 500);
        }
        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.DANG_KIEM_TRA, null, note);
    }

    /**
     * Hủy phiếu tiếp nhận (khi khách từ chối báo giá hoặc hủy trước khi sửa): -> DA_HUY.
     */
    public void huyPhieu(String maPhieu, String lyDoHuy) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        TrangThaiPhieu tt = phieu.getTrangThai();
        if (tt != TrangThaiPhieu.DANG_KIEM_TRA && tt != TrangThaiPhieu.CHO_BAO_GIA && tt != TrangThaiPhieu.CHO_SUA) {
            throw new BusinessException("Không thể hủy phiếu khi đang sửa chữa, chờ linh kiện, đã hoàn tất hoặc đã hủy.");
        }

        if (!phieuDao.huyPhieu(maPhieu, lyDoHuy)) {
            throw new BusinessException("Không thể hủy phiếu " + maPhieu + ". Vui lòng kiểm tra lại trạng thái.");
        }
    }

    /**
     * Kỹ thuật viên bắt đầu sửa chữa xe được phân công: CHO_SUA -> DANG_SUA.
     */
    public void batDauSuaChua(String maPhieu, String maKTV) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.CHO_SUA && phieu.getTrangThai() != TrangThaiPhieu.CHO_LINH_KIEN) {
            throw new BusinessException("Chỉ phiếu ở trạng thái 'Chờ sửa' hoặc 'Chờ linh kiện' mới có thể chuyển sang 'Đang sửa'.");
        }

        // Nếu phiếu chưa có KTV chính thì gán KTV đang thực hiện
        String ktvThucHien = (phieu.getNhanVienKyThuat() != null && phieu.getNhanVienKyThuat().getMaNV() != null)
                ? phieu.getNhanVienKyThuat().getMaNV()
                : maKTV;

        if (ktvThucHien == null || ktvThucHien.isBlank()) {
            throw new BusinessException("Vui lòng chỉ định Kỹ thuật viên phụ trách trước khi bắt đầu sửa.");
        }

        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.DANG_SUA, ktvThucHien);
    }

    /**
     * Tạm dừng chờ linh kiện: DANG_SUA -> CHO_LINH_KIEN.
     */
    public void choLinhKien(String maPhieu) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.DANG_SUA) {
            throw new BusinessException("Chỉ phiếu đang ở trạng thái 'Đang sửa' mới có thể tạm dừng chuyển sang 'Chờ linh kiện'.");
        }

        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.CHO_LINH_KIEN, null);
    }

    /**
     * Kỹ thuật viên hoàn tất sửa chữa và nghiệm thu xe: DANG_SUA -> HOAN_TAT.
     * Phiếu sẽ bị KHÓA hoàn toàn (Read-only).
     */
    public void hoanTatSuaChua(String maPhieu) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != TrangThaiPhieu.DANG_SUA) {
            throw new BusinessException("Chỉ phiếu đang ở trạng thái 'Đang sửa' mới có thể báo 'Hoàn tất'.");
        }

        // Chống gian lận: Kiểm tra phiếu phải có ít nhất 1 dịch vụ hoặc linh kiện
        boolean coDichVu = phieu.getChiTietDichVu() != null && !phieu.getChiTietDichVu().isEmpty();
        boolean coLinhKien = phieu.getChiTietLinhKien() != null && !phieu.getChiTietLinhKien().isEmpty();
        if (!coDichVu && !coLinhKien) {
            throw new BusinessException("Phiếu sửa chữa chưa có bất kỳ Dịch vụ hay Linh kiện nào. Vui lòng thêm hạng mục thực hiện trước khi Hoàn tất.");
        }

        phieuDao.updateTrangThai(maPhieu, TrangThaiPhieu.HOAN_TAT, null);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. THÊM / XÓA CHI TIẾT DỊCH VỤ VÀ LINH KIỆN
    // ─────────────────────────────────────────────────────────────────────────

    public void themDichVu(String maPhieu, String maDichVu, int soLuong, String ghiChu) throws Exception {
        themDichVu(maPhieu, maDichVu, soLuong, ghiChu, null);
    }

    public void themDichVu(String maPhieu, String maDichVu, int soLuong, String ghiChu, String maNVKyThuat) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " - Bị khóa toàn diện, không thể thêm dịch vụ.");
        }
        if (soLuong <= 0) {
            throw new BusinessException("Số lượng dịch vụ phải lớn hơn 0.");
        }
        if (maNVKyThuat != null && !maNVKyThuat.isBlank()
                && phieu.getNhanVienTiepNhan() != null
                && maNVKyThuat.trim().equalsIgnoreCase(phieu.getNhanVienTiepNhan().getMaNV())) {
            throw new BusinessException("Kỹ thuật viên thực hiện dịch vụ không được trùng với nhân viên tiếp nhận.");
        }

        DichVu dv = dichVuDao.findById(maDichVu);
        if (dv == null) {
            throw new BusinessException("Dịch vụ không tồn tại trong hệ thống.");
        }

        String ktv = (maNVKyThuat != null && !maNVKyThuat.isBlank())
                ? maNVKyThuat.trim()
                : (phieu.getNhanVienKyThuat() != null ? phieu.getNhanVienKyThuat().getMaNV() : null);

        phieuDao.themChiTietDichVu(maPhieu, maDichVu, soLuong, dv.getTienCong(), ghiChu, ktv);
    }

    public void phanCongKtvChoDichVu(String maPhieu, String maDichVu, String maNVKyThuat) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " - Không thể phân công lại dịch vụ.");
        }
        if (maNVKyThuat != null && !maNVKyThuat.isBlank()
                && phieu.getNhanVienTiepNhan() != null
                && maNVKyThuat.trim().equalsIgnoreCase(phieu.getNhanVienTiepNhan().getMaNV())) {
            throw new BusinessException("Kỹ thuật viên thực hiện dịch vụ không được trùng với nhân viên tiếp nhận.");
        }
        if (!phieuDao.capNhatKtvChoDichVu(maPhieu, maDichVu, maNVKyThuat)) {
            throw new BusinessException("Không tìm thấy dịch vụ " + maDichVu + " trên phiếu " + maPhieu + ".");
        }
    }

    public void xoaDichVu(String maPhieu, String maDichVu) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " - Bị khóa toàn diện, không thể xóa dịch vụ.");
        }

        phieuDao.xoaChiTietDichVu(maPhieu, maDichVu);
    }

    public void themLinhKien(String maPhieu, String maPhuTung, int soLuong, String ghiChu) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " - Bị khóa toàn diện, không thể thêm linh kiện.");
        }
        if (soLuong <= 0) {
            throw new BusinessException("Số lượng linh kiện phải lớn hơn 0.");
        }

        PhuTung pt = phuTungDao.findById(maPhuTung);
        if (pt == null) {
            throw new BusinessException("Phụ tùng không tồn tại trong hệ thống.");
        }
        if (pt.getSoLuongTon() < soLuong) {
            throw new BusinessException(String.format(
                    "Tồn kho phụ tùng '%s' không đủ (Hiện còn: %d %s, Yêu cầu: %d). Vui lòng chuyển trạng thái sang 'Chờ linh kiện'.",
                    pt.getTenPhuTung(), pt.getSoLuongTon(), pt.getDonViTinh(), soLuong));
        }

        phieuDao.themChiTietLinhKien(maPhieu, maPhuTung, soLuong, pt.getDonGiaBan(), ghiChu);
    }

    public void xoaLinhKien(String maPhieu, String maPhuTung) throws Exception {
        PhieuTiepNhanSuaChua phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new BusinessException("Không tìm thấy phiếu " + maPhieu);

        if (phieu.getTrangThai() != null && phieu.getTrangThai().isLocked()) {
            throw new BusinessException("Phiếu đã " + phieu.getTrangThai().label() + " - Bị khóa toàn diện, không thể xóa linh kiện.");
        }

        phieuDao.xoaChiTietLinhKien(maPhieu, maPhuTung);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. TRUY VẤN DỮ LIỆU
    // ─────────────────────────────────────────────────────────────────────────

    public PhieuTiepNhanSuaChua layThongTinPhieu(String maPhieu) throws SQLException {
        if (maPhieu == null || maPhieu.isBlank()) return null;
        return phieuDao.findById(maPhieu.trim());
    }

    public List<PhieuTiepNhanSuaChuaRow> layDanhSachChoTiepNhanVien(String tuKhoa, TrangThaiPhieu trangThai,
                                                                   LocalDate tuNgay, LocalDate denNgay) {
        try {
            return phieuDao.layDanhSachChoTiepNhanVien(tuKhoa, trangThai, tuNgay, denNgay);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<PhieuTiepNhanSuaChuaRow> layDanhSachTheoKTV(String maNVKyThuat, String tuKhoa, TrangThaiPhieu trangThai,
                                                           LocalDate tuNgay, LocalDate denNgay) {
        try {
            return phieuDao.layDanhSachTheoKTV(maNVKyThuat, tuKhoa, trangThai, tuNgay, denNgay);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<PhieuTiepNhanSuaChuaRow> layDanhSachDuDieuKienLapHoaDon() {
        try {
            return phieuDao.layDanhSachDuDieuKienLapHoaDon();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public DashboardData layDashboardTiepNhan() throws SQLException {
        return dashboardDao.getDashboardData();
    }

    public List<KtvWithLoad> layDanhSachKtvKemTai() throws SQLException {
        return nhanVienDao.findKyThuatVienKemTai();
    }

    public List<DichVu> layDanhSachDichVuHoatDong() throws SQLException {
        return dichVuDao.findActive();
    }

    public List<PhuTung> layDanhSachPhuTung() throws SQLException {
        return phuTungDao.findAll();
    }

    public static ChiPhiSummary tinhChiPhi(PhieuTiepNhanSuaChua phieu) {
        if (phieu == null) return new ChiPhiSummary(0, 0, 0);
        double tDv = phieu.tinhTongTienDichVu();
        double tLk = phieu.tinhTongTienLinhKien();
        return new ChiPhiSummary(tDv, tLk, tDv + tLk);
    }

    private void validateTiepNhanInput(TiepNhanInput in) {
        if (in == null) throw new IllegalArgumentException("Dữ liệu tiếp nhận không được null.");
        if (in.maKH() == null || in.maKH().isBlank()) throw new IllegalArgumentException("Vui lòng chọn khách hàng.");
        if (in.bienSo() == null || in.bienSo().isBlank()) throw new IllegalArgumentException("Vui lòng chọn phương tiện.");
        if (in.maNVTiepNhan() == null || in.maNVTiepNhan().isBlank()) throw new IllegalArgumentException("Không xác định được nhân viên tiếp nhận.");
        if (in.yeuCauBanDau() == null || in.yeuCauBanDau().isBlank()) throw new IllegalArgumentException("Vui lòng nhập yêu cầu của khách hàng.");
        if (in.soKmTiepNhan() < 0) throw new IllegalArgumentException("Số km tiếp nhận không được âm.");
        if (in.mucNhienLieu() < 0) throw new IllegalArgumentException("Mức nhiên liệu không được âm.");
    }
}

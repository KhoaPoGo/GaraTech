package test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import bus.AuthException;
import bus.BusinessException;
import bus.HoaDonBus;
import bus.KhachHangXeBus;
import bus.KhachHangXeBus.KhachHangOverview;
import bus.PhieuTiepNhanSuaChuaBus;
import bus.PhieuTiepNhanSuaChuaBus.ChiPhiSummary;
import bus.PhieuTiepNhanSuaChuaBus.TiepNhanInput;
import bus.TaiKhoanService;
import bus.YeuCauPhuTungService;
import bus.YeuCauPhuTungService.ChiTietYeuCauInput;
import entity.KhachHang;
import entity.PhieuTiepNhanSuaChua;
import entity.Xe;
import enums.Role;
import enums.User;
import util.Session;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GaraTechTest {

    private PhieuTiepNhanSuaChuaBus phieuBus;
    private YeuCauPhuTungService yeuCauPhuTungService;
    private HoaDonBus hoaDonBus;

    @BeforeEach
    void setUp() {
        phieuBus = new PhieuTiepNhanSuaChuaBus();
        yeuCauPhuTungService = new YeuCauPhuTungService();
        hoaDonBus = new HoaDonBus();
    }

    // =========================================================================
    // NHÓM 1: TÀI KHOẢN & PHÂN QUYỀN (TaiKhoanService)
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("TC01: Chặn đăng nhập khi để trống tên tài khoản")
    void testTC01_DangNhapTaiKhoanRong() {
        AuthException ex = assertThrows(AuthException.class, () -> {
            TaiKhoanService.login("   ", "Garatech@123");
        });
        assertEquals("Vui lòng nhập tài khoản nhân viên.", ex.getMessage());
    }

    @Test
    @Order(2)
    @DisplayName("TC02: Chặn đăng nhập khi mật khẩu ngắn hơn 8 ký tự")
    void testTC02_DangNhapMatKhauDuoi8KyTu() {
        AuthException ex = assertThrows(AuthException.class, () -> {
            TaiKhoanService.login("NV26001", "1234567"); // 7 ký tự
        });
        assertTrue(ex.getMessage().contains("ít nhất 8 ký tự"));
    }

    @Test
    @Order(3)
    @DisplayName("TC03: Đăng nhập hợp lệ và kiểm tra vai trò lưu vào Session")
    void testTC03_DangNhapThanhCongVaKiemTraRole() throws AuthException {
        // Tài khoản mẫu chuẩn trong hệ thống: NV26002 / Garatech@123
        User user = TaiKhoanService.login("NV26002", "Garatech@123");

        assertNotNull(user, "Đối tượng User trả về không được null");
        assertEquals("NV26002", user.maNV());
        assertEquals(Role.TIEP_NHAN, user.role());
        assertEquals(user, Session.user(), "Thông tin đăng nhập phải được lưu vào Session");
    }

    // =========================================================================
    // NHÓM 2: KHÁCH HÀNG & PHƯƠNG TIỆN (KhachHangXeBus)
    // =========================================================================

    @Test
    @Order(4)
    @DisplayName("TC04: Kiểm tra ràng buộc số điện thoại khách hàng phải đủ 10 số, bắt đầu bằng 0")
    void testTC04_ValidateSoDienThoaiKhachHang() {
        KhachHang khSaiSdt = new KhachHang();
        khSaiSdt.setHoTen("Nguyễn Văn Khách");
        khSaiSdt.setSoDienThoai("09012345"); // Chỉ có 8 số -> sai định dạng
        khSaiSdt.setDiemTichLuy(0);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            KhachHangXeBus.validateKhachHang(khSaiSdt, true);
        });
        assertTrue(ex.getMessage().contains("10 chữ số"));
    }

    @Test
    @Order(5)
    @DisplayName("TC05: Chặn cập nhật số ODO mới nhỏ hơn số km đã ghi nhận lần trước")
    void testTC05_ChanCapNhatOdoNhoHonLanTruoc() {
        KhachHang kh = new KhachHang();
        kh.setMaKH("KH001");

        Xe xe = new Xe();
        xe.setKhachHang(kh);
        xe.setBienSo("51H-12345");
        xe.setHangXe("Toyota");
        xe.setModel("Vios");
        xe.setNamSanXuat(2022);
        xe.setMauXe("Trắng");
        xe.setSoKmHienTai(39500f); // Nhập nhỏ hơn mức cũ 45000f

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            KhachHangXeBus.validateXe(xe, false, 45000f);
        });
        assertTrue(ex.getMessage().contains("không được nhỏ hơn số km đã ghi nhận lần trước"));
    }

    @Test
    @Order(6)
    @DisplayName("TC06: Chặn xóa khách hàng hoặc xe đã phát sinh lịch sử sửa chữa")
    void testTC06_ChanXoaDuLieuCoLichSu() {
        List<KhachHangOverview> dsKhach = KhachHangXeBus.getAll();
        // Tìm khách hàng đầu tiên đã có xe trong CSDL để kiểm tra ràng buộc xóa
        for (KhachHangOverview item : dsKhach) {
            if (item.soLuongXe() > 0) {
                assertThrows(IllegalArgumentException.class, () -> {
                    KhachHangXeBus.xoaKhachHang(item.maKH());
                }, "Hệ thống phải chặn xóa khách hàng đã có phương tiện/giao dịch liên kết");
                break;
            }
        }
    }

    // =========================================================================
    // NHÓM 3: TIẾP NHẬN, ĐIỀU PHỐI & SỬA CHỮA (PhieuTiepNhanSuaChuaBus)
    // =========================================================================

    @Test
    @Order(7)
    @DisplayName("TC07: Chặn lập phiếu tiếp nhận khi để trống yêu cầu ban đầu của khách")
    void testTC07_ChanLapPhieuThieuYeuCauBanDau() {
        TiepNhanInput inputThieuYeuCau = new TiepNhanInput(
                "KH001",
                "51H-12345",
                "NV26002",
                "NV26003",
                50000f,
                0.5f,
                "   ", // Yêu cầu ban đầu bị bỏ trống
                "Trầy nhẹ cản trước",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(4)
        );

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            phieuBus.taoPhieuTiepNhan(inputThieuYeuCau, List.of());
        });
        assertEquals("Vui lòng nhập yêu cầu của khách hàng.", ex.getMessage());
    }

    @Test
    @Order(8)
    @DisplayName("TC08: Chặn phân công kỹ thuật viên trùng với nhân viên tiếp nhận")
    void testTC08_ChanKtvTrungNhanVienTiepNhan() {
        TiepNhanInput inputTrungNhanVien = new TiepNhanInput(
                "KH001",
                "51H-12345",
                "NV26002",
                "NV26002", // Trùng mã nhân viên tiếp nhận
                50000f,
                0.5f,
                "Bảo dưỡng định kỳ",
                "Bình thường",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(3)
        );

        // Nếu KH001 và 51H-12345 hợp lệ trong DB, hệ thống sẽ ném BusinessException
        assertThrows(Exception.class, () -> {
            phieuBus.taoPhieuTiepNhan(inputTrungNhanVien, List.of());
        });
    }

    @Test
    @Order(9)
    @DisplayName("TC09: Tính tổng chi phí dịch vụ và linh kiện trên phiếu sửa chữa")
    void testTC09_TinhChiPhiPhieuSuaChua() {
        // Kiểm tra hàm static tinhChiPhi với phiếu rỗng
        ChiPhiSummary emptySummary = PhieuTiepNhanSuaChuaBus.tinhChiPhi(null);
        assertEquals(0.0, emptySummary.tongCong(), 0.01);

        // Kiểm tra với đối tượng PhieuTiepNhanSuaChua khởi tạo mới
        PhieuTiepNhanSuaChua phieuMoi = new PhieuTiepNhanSuaChua();
        ChiPhiSummary summary = PhieuTiepNhanSuaChuaBus.tinhChiPhi(phieuMoi);
        assertEquals(summary.tienDichVu() + summary.tienLinhKien(), summary.tongCong(), 0.01);
    }

    // =========================================================================
    // NHÓM 4: YÊU CẦU XUẤT PHỤ TÙNG & KHO (YeuCauPhuTungService)
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("TC10: Chặn gửi yêu cầu xuất kho khi danh sách phụ tùng rỗng")
    void testTC10_ChanYeuCauXuatKhoDanhSachRong() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            yeuCauPhuTungService.guiYeuCauXuatPhuTung(
                    "PTN-2601-0001",
                    "NV26003",
                    "Thay thế bảo dưỡng",
                    List.of() // Danh sách rỗng
            );
        });
        assertEquals("Vui lòng chọn ít nhất một phụ tùng.", ex.getMessage());
    }

    @Test
    @Order(11)
    @DisplayName("TC11: Chặn gửi yêu cầu xuất kho khi số lượng <= 0 hoặc trùng mã phụ tùng")
    void testTC11_ChanSoLuongAmVaTrungMaPhuTung() {
        // Trường hợp 1: Số lượng <= 0
        List<ChiTietYeuCauInput> dsSoLuongAm = List.of(
                new ChiTietYeuCauInput("PT001", 0, "Thay lọc nhớt")
        );
        assertThrows(IllegalArgumentException.class, () -> {
            yeuCauPhuTungService.guiYeuCauXuatPhuTung("PTN-2601-0001", "NV26003", "Sửa chữa", dsSoLuongAm);
        });

        // Trường hợp 2: Trùng mã phụ tùng trong cùng 1 phiếu yêu cầu
        List<ChiTietYeuCauInput> dsTrungMa = List.of(
                new ChiTietYeuCauInput("PT001", 1, "Lần 1"),
                new ChiTietYeuCauInput("pt001", 2, "Lần 2")
        );
        IllegalArgumentException exTrung = assertThrows(IllegalArgumentException.class, () -> {
            yeuCauPhuTungService.guiYeuCauXuatPhuTung("PTN-2601-0001", "NV26003", "Sửa chữa", dsTrungMa);
        });
        assertTrue(exTrung.getMessage().contains("Phụ tùng bị trùng"));
    }

    @Test
    @Order(12)
    @DisplayName("TC12: Chặn thêm linh kiện vào phiếu sửa chữa nếu số lượng vượt tồn kho")
    void testTC12_ChanThemLinhKienVuotTonKho() {
        assertThrows(BusinessException.class, () -> {
            // Giả sử yêu cầu số lượng cực lớn (99999) chắc chắn vượt tồn kho thực tế
            phieuBus.themLinhKien("PTN-2601-0001", "PT001", 99999, "Test vượt tồn");
        });
    }

    // =========================================================================
    // NHÓM 5: HÓA ĐƠN & THANH TOÁN (HoaDonBus)
    // =========================================================================

    @Test
    @Order(13)
    @DisplayName("TC13: Chặn thanh toán chuyển khoản nếu thiếu mã giao dịch ngân hàng")
    void testTC13_ChanChuyenKhoanThieuMaGiaoDich() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            hoaDonBus.lapHoaDonVaThanhToan(
                    "PTN-2601-0001",
                    "NV26002",
                    0,
                    0,
                    8.0,
                    "Chuyển khoản",
                    "   " // Thiếu mã giao dịch ngân hàng
            );
        });
        assertEquals("Phương thức Chuyển khoản bắt buộc phải nhập mã giao dịch ngân hàng.", ex.getMessage());
    }

    @Test
    @Order(14)
    @DisplayName("TC14: Chặn lập hóa đơn với phương thức thanh toán không hợp lệ hoặc VAT/Giảm giá âm")
    void testTC14_ValidateDuLieuThanhToanHoaDon() {
        // Sai phương thức thanh toán (chỉ chấp nhận Tiền mặt hoặc Chuyển khoản)
        assertThrows(IllegalArgumentException.class, () -> {
            hoaDonBus.lapHoaDonVaThanhToan("PTN-2601-0001", "NV26002", 0, 0, 8.0, "Quẹt thẻ", null);
        });

        // Giảm giá âm
        assertThrows(IllegalArgumentException.class, () -> {
            hoaDonBus.lapHoaDonVaThanhToan("PTN-2601-0001", "NV26002", 0, -50000, 8.0, "Tiền mặt", null);
        });

        // Thuế VAT vượt quá 100%
        assertThrows(IllegalArgumentException.class, () -> {
            hoaDonBus.lapHoaDonVaThanhToan("PTN-2601-0001", "NV26002", 0, 0, 120.0, "Tiền mặt", null);
        });
    }
}
package connectDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Kiểm tra môi trường lúc khởi động (màn hình chờ gọi): có kết nối được SQL Server không và CSDL đã có các bảng lõi chưa.
 * Mục đích: báo lỗi cấu hình ngay từ đầu bằng tiếng Việt dễ hiểu thay vì để người dùng gặp lỗi khó hiểu khi đăng nhập.
 * Chỉ kiểm tra các bảng lõi có ở mọi phiên bản schema, không phụ thuộc cách gộp phiếu tiếp nhận / sửa chữa.
 */
public final class StartupCheck {
    public enum Ket { OK, KHONG_KET_NOI, THIEU_BANG }

    public record Result(Ket ket, String thongBao) {
        public boolean ok() { return ket == Ket.OK; }
    }

    private static final List<String> BANG_BAT_BUOC = List.of("NhanVien", "TaiKhoan", "KhachHang", "Xe", "DichVu", "PhuTung", "HoaDon");
    private static final int GIAY_CHO_TOI_DA = 5;

    private StartupCheck() {}

    /**
     * @param baoBuoc nhận (phần trăm tiến độ, nội dung bước đang làm) để màn hình chờ hiển thị; có thể là no-op.
     */
    public static Result kiemTra(BiConsumer<Integer, String> baoBuoc) {
        baoBuoc.accept(25, "Đang đọc cấu hình…");
        ConnectDB.demoMode();                       // buộc nạp db.properties / db.local.properties
        baoBuoc.accept(55, "Đang kết nối cơ sở dữ liệu…");
        DriverManager.setLoginTimeout(GIAY_CHO_TOI_DA);
        try (Connection c = ConnectDB.getConnection()) {
            baoBuoc.accept(85, "Đang kiểm tra cấu trúc dữ liệu…");
            List<String> thieu = bangConThieu(c);
            baoBuoc.accept(100, "Sẵn sàng");
            if (thieu.isEmpty()) return new Result(Ket.OK, "");
            return new Result(Ket.THIEU_BANG, "Cơ sở dữ liệu còn thiếu bảng: " + String.join(", ", thieu)
                    + ". Hãy chạy lại sql/01_TaoBang.sql rồi sql/02_ThemDuLieu.sql trong SSMS.");
        } catch (SQLException e) {
            return new Result(Ket.KHONG_KET_NOI, giaiThich(e));
        }
    }

    /** Các bảng lõi chưa có. Không đọc được danh mục bảng (thiếu quyền) thì coi như đủ, đừng chặn người dùng oan. */
    private static List<String> bangConThieu(Connection c) {
        Set<String> co = new HashSet<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT name FROM sys.tables");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) co.add(rs.getString(1).toLowerCase(Locale.ROOT));
        } catch (SQLException e) {
            return List.of();
        }
        List<String> thieu = new ArrayList<>();
        for (String b : BANG_BAT_BUOC) if (!co.contains(b.toLowerCase(Locale.ROOT))) thieu.add(b);
        return thieu;
    }

    /** Đổi lỗi kết nối thành hướng dẫn cụ thể. */
    static String giaiThich(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        String low = m.toLowerCase(Locale.ROOT);
        if (low.contains("cannot open database"))
            return "Chưa có cơ sở dữ liệu. Hãy chạy sql/01_TaoBang.sql (rồi 02_ThemDuLieu.sql) trong SSMS.";
        if (low.contains("login failed"))
            return "SQL Server từ chối tên đăng nhập hoặc mật khẩu. Hãy kiểm tra db.user và db.password trong db.local.properties.";
        String st = e.getSQLState();
        if (low.contains("tcp/ip") || low.contains("connection refused") || low.contains("timed out") || (st != null && st.startsWith("08")))
            return "Không kết nối được tới SQL Server. Hãy kiểm tra dịch vụ SQL Server đã chạy, đã bật TCP/IP (cổng 1433) và db.url đúng.";
        if (low.contains("no suitable driver"))
            return "Thiếu hoặc sai db.url trong db.properties / db.local.properties.";
        String gon = m.replaceAll("\\s+", " ").trim();
        return "Lỗi cơ sở dữ liệu: " + (gon.length() > 160 ? gon.substring(0, 160) + "…" : gon);
    }
}

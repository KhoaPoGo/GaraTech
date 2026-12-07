package enums;

/**
 * Enum trạng thái chuẩn của Phiếu tiếp nhận - sửa chữa (PhieuTiepNhanSuaChua):
 * 1. Đang kiểm tra (DANG_KIEM_TRA)
 * 2. Chờ xác nhận báo giá (CHO_BAO_GIA)
 * 3. Chờ sửa chữa (CHO_SUA)
 * 4. Đang sửa chữa (DANG_SUA)
 * 5. Chờ linh kiện (CHO_LINH_KIEN)
 * 6. Hoàn tất (HOAN_TAT)
 * 7. Đã hủy (DA_HUY)
 *
 * Luồng chuyển đổi hợp lệ:
 * DANG_KIEM_TRA -> CHO_BAO_GIA -> CHO_SUA -> DANG_SUA <-> CHO_LINH_KIEN -> HOAN_TAT
 * (Có thể chuyển thẳng DANG_KIEM_TRA -> CHO_SUA khi khách đã chốt dịch vụ tại quầy,
 *  hoặc hủy sang DA_HUY trước khi bắt đầu sửa chữa.)
 */
public enum TrangThaiPhieu {
    DANG_KIEM_TRA("Đang kiểm tra"),
    CHO_BAO_GIA("Chờ xác nhận báo giá"),
    CHO_SUA("Chờ sửa chữa"),
    DANG_SUA("Đang sửa chữa"),
    CHO_LINH_KIEN("Chờ linh kiện"),
    HOAN_TAT("Hoàn tất"),
    DA_THANH_TOAN("Đã thanh toán"),
    DA_HUY("Đã hủy");

    private final String label;

    TrangThaiPhieu(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean isLocked() {
        return this == HOAN_TAT || this == DA_THANH_TOAN || this == DA_HUY;
    }

    /**
     * Chuyển đổi an toàn từ chuỗi trong cơ sở dữ liệu (hỗ trợ cả mã code, label mới và dữ liệu cũ).
     */
    public static TrangThaiPhieu fromDb(String text) {
        if (text == null || text.isBlank()) return DANG_KIEM_TRA;
        String trimmed = text.trim();

        // 1. Khớp theo name hoặc label chính thức
        for (TrangThaiPhieu tt : values()) {
            if (tt.name().equalsIgnoreCase(trimmed) || tt.label.equalsIgnoreCase(trimmed)) {
                return tt;
            }
        }

        // 2. Tương thích ánh xạ dữ liệu cũ nếu database còn lưu chuỗi cũ
        String upper = trimmed.toUpperCase();
        if (upper.contains("KIEM_TRA") || upper.contains("KIỂM TRA")) {
            return DANG_KIEM_TRA;
        }
        if (upper.contains("BAO_GIA") || upper.contains("BÁO GIÁ")) {
            return CHO_BAO_GIA;
        }
        if (upper.contains("HUY") || upper.contains("HỦY")) {
            return DA_HUY;
        }
        if (upper.contains("CHO_LINH_KIEN") || upper.contains("CHỜ LINH KIỆN") || upper.contains("CHO LINH KIEN")) {
            return CHO_LINH_KIEN;
        }
        if (upper.contains("DANG_SUA") || upper.contains("ĐANG SỬA") || upper.contains("DANG SUA")) {
            return DANG_SUA;
        }
        if (upper.contains("THANH_TOAN") || upper.contains("THANH TOÁN")) {
            return DA_THANH_TOAN;
        }
        if (upper.contains("HOAN") || upper.contains("HOÀN") || upper.contains("BAN_GIAO") || upper.contains("BÀN GIAO")) {
            return HOAN_TAT;
        }

        return CHO_SUA;
    }

    @Override
    public String toString() {
        return label;
    }
}

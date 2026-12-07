package gui.panel;

import connectDB.ConnectDB;
import dao.PhieuNhapKhoDao;
import dao.PhieuNhapKhoDao.DongNhap;
import gui.component.BasePanel;
import gui.component.UI;
import util.Session;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NhapKhoPanel extends BasePanel {
    private record NhaCC(String ma, String ten) {
        @Override public String toString() { return ma + " - " + ten; }
    }
    private record VatTu(String ma, String ten, int ton, BigDecimal gia) {
        @Override public String toString() { return ma + " - " + ten; }
    }

    private final JComboBox<NhaCC> nhaCC = new JComboBox<>();
    private final JComboBox<VatTu> vatTu = new JComboBox<>();
    private final JSpinner soLuong = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final JTextField gia = new JTextField(), ghiChu = new JTextField();
    private final JLabel tongLo = UI.h2("Tổng lô hàng: 0 đ"), thanhTien = new JLabel("0 đ");
    private final DefaultTableModel model = UI.readOnlyModel("Mã PT", "Tên phụ tùng", "Số lượng",
            "Đơn giá", "Thành tiền", "Tồn trước", "Tồn sau");
    private final List<DongNhap> chiTiet = new ArrayList<>();
    private final DecimalFormat df = new DecimalFormat("#,##0 đ");
    private final PhieuNhapKhoDao dao = new PhieuNhapKhoDao();

    public NhapKhoPanel() {
        super("KHO", "Lập phiếu nhập kho", "Chọn phụ tùng, kiểm tra lô hàng và lưu phiếu nhập.");
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 3));
        form.setBorder(UI.pad(12, 12, 12, 12));
        form.add(UI.h2("Thông tin nhập"));
        form.add(new JLabel("Nhà cung cấp")); form.add(nhaCC);
        form.add(new JLabel("Ghi chú")); form.add(ghiChu);
        form.add(new JLabel("Phụ tùng")); form.add(vatTu);
        form.add(new JLabel("Số lượng")); form.add(soLuong);
        form.add(new JLabel("Đơn giá nhập (đ)")); form.add(gia);
        form.add(thanhTien);
        JButton them = UI.secondaryButton("Thêm vào lô");
        form.add(them);
        form.setPreferredSize(new Dimension(245, 420));

        JTable table = UI.table(model);
        JPanel loHang = new JPanel(new BorderLayout(8, 8));
        loHang.setBorder(UI.pad(12, 12, 12, 12));
        loHang.add(UI.h2("Chi tiết lô hàng"), BorderLayout.NORTH);
        loHang.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton xoa = UI.secondaryButton("Xóa dòng");
        JPanel foot = new JPanel(new BorderLayout());
        foot.add(tongLo, BorderLayout.WEST);
        foot.add(xoa, BorderLayout.EAST);
        loHang.add(foot, BorderLayout.SOUTH);
        body.setLayout(new BorderLayout(12, 0));
        body.add(form, BorderLayout.WEST);
        body.add(loHang, BorderLayout.CENTER);
        JButton luu = UI.primaryButton("Lưu phiếu nhập");
        actions.add(luu);

        vatTu.addActionListener(e -> {
            VatTu pt = (VatTu) vatTu.getSelectedItem();
            gia.setText(pt == null ? "" : pt.gia().toPlainString());
        });
        soLuong.addChangeListener(e -> hienThanhTien());
        gia.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hienThanhTien(); }
            public void removeUpdate(DocumentEvent e) { hienThanhTien(); }
            public void changedUpdate(DocumentEvent e) { hienThanhTien(); }
        });
        them.addActionListener(e -> themDong());
        xoa.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                chiTiet.remove(r);
                model.removeRow(r);
                capNhatTong();
            }
        });
        luu.addActionListener(e -> luuPhieu());
    }

    @Override public void onShow() {
        if (!chiTiet.isEmpty()) return;
        nhaCC.removeAllItems();
        vatTu.removeAllItems();
        try (Connection c = ConnectDB.getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT maNCC, tenNCC FROM NhaCungCap ORDER BY tenNCC")) {
                while (rs.next()) nhaCC.addItem(new NhaCC(rs.getString(1), rs.getString(2)));
            }
            try (ResultSet rs = st.executeQuery("SELECT maPhuTung, tenPhuTung, soLuongTon, donGiaNhap FROM PhuTung WHERE trangThaiKinhDoanh=0 ORDER BY tenPhuTung")) {
                while (rs.next()) vatTu.addItem(new VatTu(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4)));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu nhập kho: " + e.getMessage());
        }
    }

    private BigDecimal donGia() {
        String raw = gia.getText().trim();
        if (!raw.matches("[0-9]{1,18}")) throw new IllegalArgumentException("Đơn giá phải là số nguyên từ 0 đến 18 chữ số.");
        return new BigDecimal(raw);
    }

    private void hienThanhTien() {
        try {
            thanhTien.setText("Thành tiền: " + df.format(donGia().multiply(BigDecimal.valueOf((int) soLuong.getValue()))));
        } catch (IllegalArgumentException e) {
            thanhTien.setText("Kiểm tra đơn giá");
        }
    }

    private void themDong() {
        VatTu pt = (VatTu) vatTu.getSelectedItem();
        if (pt == null) return;
        try {
            soLuong.commitEdit();
            int sl = (int) soLuong.getValue();
            BigDecimal dg = donGia();
            int index = 0;
            while (index < chiTiet.size() && !chiTiet.get(index).maPhuTung().equals(pt.ma())) index++;
            if (index < chiTiet.size()) {
                DongNhap old = chiTiet.get(index);
                if (!old.donGia().equals(dg)) throw new IllegalArgumentException("Hãy xóa dòng cũ trước khi đổi đơn giá.");
                sl = Math.addExact(sl, old.soLuong());
            }
            DongNhap dong = new DongNhap(pt.ma(), sl, dg);
            int tonSau = Math.addExact(pt.ton(), sl);
            if (index == chiTiet.size()) {
                chiTiet.add(dong);
                model.addRow(new Object[]{pt.ma(), pt.ten(), sl, df.format(dg), df.format(dong.thanhTien()), pt.ton(), tonSau});
            } else {
                chiTiet.set(index, dong);
                model.setValueAt(sl, index, 2);
                model.setValueAt(df.format(dong.thanhTien()), index, 4);
                model.setValueAt(tonSau, index, 6);
            }
            capNhatTong();
        } catch (IllegalArgumentException | ArithmeticException | java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ: " + e.getMessage());
        }
    }

    private BigDecimal tongTien() {
        return chiTiet.stream().map(DongNhap::thanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void capNhatTong() { tongLo.setText("Tổng lô hàng: " + df.format(tongTien())); }

    private void luuPhieu() {
        NhaCC ncc = (NhaCC) nhaCC.getSelectedItem();
        if (ncc == null || chiTiet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn nhà cung cấp và thêm phụ tùng trước khi lưu.");
            return;
        }
        String note = ghiChu.getText().trim();
        String ma;
        try {
            ma = dao.luu(ncc.ma(), Session.maNV(), note, chiTiet);
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Không lưu được phiếu nhập: " + e.getMessage());
            return;
        }
        List<String[]> items = new ArrayList<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            String[] row = new String[5];
            for (int col = 0; col < row.length; col++) row[col] = model.getValueAt(r, col).toString();
            items.add(row);
        }
        BigDecimal tong = tongTien();
        chiTiet.clear();
        model.setRowCount(0);
        ghiChu.setText("");
        capNhatTong();
        if (JOptionPane.showConfirmDialog(this, "Đã lưu " + ma + ". Bạn muốn in hoặc lưu PDF?",
                "Nhập kho thành công", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            xuatHoaDonPDF(ma, ncc.ten(), Session.user().hoTen(), note, items, tong);
        }
        onShow();
    }

    private static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    private void xuatHoaDonPDF(String maPN, String tenNCC, String nhanVien, String ghiChu, List<String[]> items, BigDecimal tongCong) {
        try {
            // Tự động tạo thư mục "hoa_don" nằm ngay trong thư mục gốc của project GaraTech
            java.io.File folder = new java.io.File("hoa_don");
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // Đường dẫn file hóa đơn (dạng HTML chuẩn in ấn, mở trực tiếp trên trình duyệt để In/Lưu PDF 1 click)
            java.io.File file = new java.io.File(folder, "HoaDonNhapKho_" + maPN + ".html");
            String ngayLap = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

            StringBuilder sb = new StringBuilder();
            sb.append("<html><head><meta charset='UTF-8'><title>Hóa đơn ").append(maPN).append("</title>");
            sb.append("<style>");
            sb.append("body { font-family: Arial, sans-serif; padding: 30px; max-width: 800px; margin: auto; }");
            sb.append("h2, h1 { text-align: center; margin: 5px 0; }");
            sb.append("table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            sb.append("th, td { border: 1px solid #333; padding: 10px; text-align: left; }");
            sb.append("th { background-color: #f2f2f2; }");
            sb.append(".total { text-align: right; font-size: 18px; font-weight: bold; color: #d9534f; margin-top: 15px; }");
            sb.append(".sign { display: flex; justify-content: space-between; margin-top: 40px; text-align: center; }");
            sb.append("@media print { .no-print { display: none; } }");
            sb.append("</style></head><body onload='window.print()'>");

            sb.append("<div class='no-print' style='text-align:right; margin-bottom:15px;'>");
            sb.append("<button onclick='window.print()' style='padding:8px 16px; background:#16a34a; color:#fff; border:none; border-radius:4px; cursor:pointer; font-weight:bold;'>In / Lưu thành PDF</button>");
            sb.append("</div>");

            sb.append("<h2>HỆ THỐNG QUẢN LÝ GARA Ô TÔ - GARATECH</h2>");
            sb.append("<h1>HÓA ĐƠN NHẬP KHO PHỤ TÙNG</h1><hr>");
            sb.append("<p><b>Mã phiếu nhập:</b> ").append(maPN).append(" &nbsp;&nbsp;|&nbsp;&nbsp; <b>Ngày lập:</b> ").append(ngayLap).append("</p>");
            sb.append("<p><b>Nhà cung cấp:</b> ").append(html(tenNCC)).append("</p>");
            sb.append("<p><b>Nhân viên kho:</b> ").append(html(nhanVien)).append("</p>");
            if (!ghiChu.isEmpty()) {
                sb.append("<p><b>Ghi chú:</b> ").append(html(ghiChu)).append("</p>");
            }

            sb.append("<table><thead><tr><th>Mã PT</th><th>Tên phụ tùng</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead><tbody>");
            for (String[] r : items) {
                sb.append("<tr><td>").append(html(r[0])).append("</td><td>").append(html(r[1])).append("</td><td>")
                  .append(r[2]).append("</td><td>").append(r[3]).append("</td><td>").append(r[4]).append("</td></tr>");
            }
            sb.append("</tbody></table>");
            sb.append("<div class='total'>TỔNG TIỀN THANH TOÁN: ").append(df.format(tongCong)).append("</div>");

            sb.append("<div class='sign'>");
            sb.append("<div><b>Đại diện Nhà cung cấp</b><br><i>(Ký, ghi rõ họ tên)</i></div>");
            sb.append("<div><b>Nhân viên lập phiếu</b><br><i>(Ký, ghi rõ họ tên)</i><br><br><br><b>").append(html(nhanVien)).append("</b></div>");
            sb.append("</div></body></html>");

            java.nio.file.Files.writeString(file.toPath(), sb.toString(), java.nio.charset.StandardCharsets.UTF_8);

            // Thông báo đường dẫn chính xác và tự động mở hóa đơn lên màn hình
            JOptionPane.showMessageDialog(this, "Đã lưu hóa đơn tại:\n" + file.getAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất hóa đơn: " + ex.getMessage());
        }
    }
}
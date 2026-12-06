package gui.panel;

import bus.PhieuTiepNhanSuaChuaBus;
import dao.CongViecKTVDao;
import dao.DichVuDao;
import dao.PhuTungDao;
import entity.ChiTietDichVu;
import entity.ChiTietLinhKien;
import entity.DichVu;
import entity.PhieuTiepNhanSuaChua;
import entity.PhuTung;
import gui.Navigator;
import gui.component.BasePanel;
import gui.component.Msg;
import gui.component.StatusBadge;
import gui.component.Theme;
import gui.component.UI;
import util.Fmt;
import util.RoundedPanel;
import util.Session;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình Nhiệm vụ Kiểm tra & Chẩn đoán xe dành cho Kỹ thuật viên.
 * Thiết kế theo bố cục mẫu:
 * - Header: 2 badge "Đang kiểm tra" và "Đã gửi báo giá"
 * - Cột trái: Ô tìm kiếm xe + Bảng danh sách xe cần kiểm tra / đã gửi báo giá
 * - Cột phải: Thông tin xe + 2 ô Yêu cầu khách / Kết luận kiểm tra
 *   + Thanh chọn Dịch vụ & Phụ tùng + Bảng hạng mục đề xuất + Tổng chi phí dự kiến
 *   + Nút "Gửi kết quả kiểm tra cho Tiếp nhận"
 */
public final class KiemTraXeKTVPanel extends BasePanel {

    private static final String DANG_KIEM_TRA = "Đang kiểm tra";
    private static final String CHO_BAO_GIA = "Chờ xác nhận báo giá";

    private static final Color MAU_CAM = new Color(0xEA6A1F);
    private static final Color MAU_CAM_HOVER = new Color(0xD45A10);
    private static final Color MAU_XANH_DUONG = new Color(0x2563EB);
    private static final Color MAU_XANH_LA = new Color(0x059669);
    private static final Color MAU_DO_XOA = new Color(0xDC2626);

    private static final DateTimeFormatter SHORT_DT = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final CongViecKTVDao congViecDao = new CongViecKTVDao();
    private final DichVuDao dichVuDao = new DichVuDao();
    private final PhuTungDao phuTungDao = new PhuTungDao();
    private final PhieuTiepNhanSuaChuaBus phieuBus = new PhieuTiepNhanSuaChuaBus();

    // Dữ liệu
    private final List<CongViecKTVDao.TicketRow> danhSachXeGoc = new ArrayList<>();
    private final List<CongViecKTVDao.TicketRow> danhSachXeHienThi = new ArrayList<>();
    private final List<HangMucItem> danhSachHangMuc = new ArrayList<>();
    private CongViecKTVDao.TicketRow xeDangChon;
    private boolean loadingSelection;

    // Badges header
    private final PillBadge lblBadgeDangKiemTra = new PillBadge(
            "Đang kiểm tra: 0 xe", new Color(0xEFF6FF), new Color(0xBFDBFE), MAU_XANH_DUONG);
    private final PillBadge lblBadgeDaGuiBaoGia = new PillBadge(
            "Đã gửi báo giá: 0 xe", new Color(0xFEF3C7), new Color(0xFDE68A), new Color(0xB45309));

    // Cột trái
    private final JTextField txtTimKiemXe = new JTextField();
    private final JButton btnLamMoiXe = UI.secondaryButton("Làm mới");
    private final DefaultTableModel modelBangXe = UI.readOnlyModel("Biển số", "Dòng xe", "Hẹn trả", "Trạng thái");
    private final JTable tblXe = UI.table(modelBangXe);
    private final JLabel lblTongSoXe = UI.muted("Tổng: 0 xe trong danh sách");

    // Cột phải
    private final JLabel lblBienSoXe = UI.label("—", Font.BOLD, 16, Theme.NAVY);
    private final JLabel lblMaTiepNhanPill = UI.muted("[—]");
    private final JLabel lblDongXe = UI.label("—", Font.PLAIN, 12, Theme.TEXT);
    private final JLabel lblKTVPhuTrach = UI.label("• KTV Khám: —", Font.BOLD, 12, MAU_CAM);
    private final JButton btnLichSuXe = linkButton("Lịch sử xe ↗");
    private final StatusBadge badgeTrangThaiXe = new StatusBadge("—");
    private final JLabel lblOdoXe = UI.muted("Odo: 0 km");

    private final JTextArea txtYeuCauKhach = new JTextArea();
    private final JTextArea txtKetLuanKiemTra = new JTextArea();

    private final JComboBox<DichVuOption> cbDichVu = new JComboBox<>();
    private final JSpinner spSoLuongDV = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JButton btnThemDichVu = solidButton("Thêm", MAU_XANH_DUONG);

    private final JComboBox<PhuTungOption> cbPhuTung = new JComboBox<>();
    private final JSpinner spSoLuongPT = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton btnThemPhuTung = solidButton("Thêm", MAU_XANH_LA);

    private final DefaultTableModel modelHangMuc = UI.readOnlyModel(
            "Loại", "Mã hạng mục", "Tên dịch vụ / Phụ tùng", "SL", "Đơn giá", "Thành tiền", "Xóa");
    private final JTable tblHangMuc = UI.table(modelHangMuc);

    private final JLabel lblTongChiPhiDuKien = UI.label("0 đ", Font.BOLD, 15, MAU_CAM);
    private final JButton btnGuiKetQua = solidButton("Gửi kết quả kiểm tra cho Tiếp nhận", MAU_CAM);

    private record HangMucItem(boolean laDichVu, String ma, String ten, int soLuong, double donGia, double thanhTien) {}

    private static final class DichVuOption {
        final DichVu dv;
        DichVuOption(DichVu dv) { this.dv = dv; }
        @Override public String toString() {
            return dv == null ? "-- Chọn dịch vụ kỹ thuật --"
                    : dv.getTenDichVu() + " (" + Fmt.money(dv.getTienCong()) + ")";
        }
    }

    private static final class PhuTungOption {
        final PhuTung pt;
        PhuTungOption(PhuTung pt) { this.pt = pt; }
        @Override public String toString() {
            return pt == null ? "-- Chọn phụ tùng / vật tư --"
                    : pt.getTenPhuTung() + " (" + Fmt.money(pt.getDonGiaBan()) + " · Tồn: " + pt.getSoLuongTon() + ")";
        }
    }

    public KiemTraXeKTVPanel() {
        super("KỸ THUẬT VIÊN · KIỂM TRA & CHẨN ĐOÁN",
                "Nhiệm vụ kiểm tra & chẩn đoán xe",
                "Kiểm tra tình trạng xe mới tiếp nhận, chẩn đoán lỗi và đề xuất báo giá cho Tiếp nhận viên.");

        actions.add(lblBadgeDangKiemTra);
        actions.add(lblBadgeDaGuiBaoGia);

        JPanel pnlNoiDung = new JPanel(new BorderLayout(16, 0));
        pnlNoiDung.setOpaque(false);
        pnlNoiDung.add(taoCotTraiDanhSachXe(), BorderLayout.WEST);
        pnlNoiDung.add(taoCotPhaiKiemTra(), BorderLayout.CENTER);

        body.add(pnlNoiDung, BorderLayout.CENTER);

        initEvents();
        taiLaiDanhMuc();
        taiLaiDanhSachXe(null);
    }

    private JPanel taoCotTraiDanhSachXe() {
        RoundedPanel cardTrai = new RoundedPanel(12, Color.WHITE);
        cardTrai.setLayout(new BorderLayout(0, 10));
        cardTrai.setPreferredSize(new Dimension(385, 0));
        cardTrai.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel pnlTimKiem = new JPanel(new BorderLayout(8, 0));
        pnlTimKiem.setOpaque(false);
        txtTimKiemXe.setFont(Theme.font(Font.PLAIN, 12));
        txtTimKiemXe.putClientProperty("JTextField.placeholderText", "Tìm theo biển số, mã phiếu...");
        txtTimKiemXe.setPreferredSize(new Dimension(0, 34));
        btnLamMoiXe.setPreferredSize(new Dimension(92, 34));
        pnlTimKiem.add(txtTimKiemXe, BorderLayout.CENTER);
        pnlTimKiem.add(btnLamMoiXe, BorderLayout.EAST);
        cardTrai.add(pnlTimKiem, BorderLayout.NORTH);

        tblXe.setRowHeight(38);
        tblXe.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblXe.setShowVerticalLines(true);
        tblXe.getTableHeader().setPreferredSize(new Dimension(0, 34));

        TableColumnModel cm = tblXe.getColumnModel();
        cm.getColumn(0).setPreferredWidth(92);
        cm.getColumn(1).setPreferredWidth(105);
        cm.getColumn(2).setPreferredWidth(80);
        cm.getColumn(3).setPreferredWidth(105);

        cm.getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setFont(Theme.font(Font.BOLD, 12));
                return comp;
            }
        });
        cm.getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                String tt = v != null ? v.toString() : "";
                lbl.setFont(Theme.font(Font.BOLD, 11));
                lbl.setForeground(CHO_BAO_GIA.equals(tt) ? new Color(0xB45309) : MAU_CAM);
                return lbl;
            }
        });

        JScrollPane sp = new JScrollPane(tblXe);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        cardTrai.add(sp, BorderLayout.CENTER);

        lblTongSoXe.setFont(Theme.font(Font.ITALIC, 11));
        cardTrai.add(lblTongSoXe, BorderLayout.SOUTH);
        return cardTrai;
    }

    private JPanel taoCotPhaiKiemTra() {
        RoundedPanel cardPhai = new RoundedPanel(12, Color.WHITE);
        cardPhai.setLayout(new BorderLayout(0, 12));
        cardPhai.setBorder(new EmptyBorder(16, 18, 16, 18));

        // 1. Thông số xe + Yêu cầu & Kết luận kiểm tra
        JPanel pnlDau = new JPanel(new BorderLayout(0, 10));
        pnlDau.setOpaque(false);

        JPanel pnlThongTin = new JPanel(new BorderLayout());
        pnlThongTin.setOpaque(false);

        JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlTrai.setOpaque(false);
        pnlTrai.add(lblBienSoXe);
        pnlTrai.add(lblMaTiepNhanPill);
        pnlTrai.add(Box.createHorizontalStrut(4));
        pnlTrai.add(lblDongXe);
        pnlTrai.add(Box.createHorizontalStrut(6));
        pnlTrai.add(lblKTVPhuTrach);
        pnlTrai.add(Box.createHorizontalStrut(6));
        pnlTrai.add(btnLichSuXe);

        JPanel pnlPhai = new JPanel(new GridLayout(2, 1, 0, 3));
        pnlPhai.setOpaque(false);
        JPanel wrapBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        wrapBadge.setOpaque(false);
        wrapBadge.add(badgeTrangThaiXe);
        lblOdoXe.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlPhai.add(wrapBadge);
        pnlPhai.add(lblOdoXe);

        pnlThongTin.add(pnlTrai, BorderLayout.CENTER);
        pnlThongTin.add(pnlPhai, BorderLayout.EAST);
        pnlDau.add(pnlThongTin, BorderLayout.NORTH);

        JPanel pnlHaiO = new JPanel(new GridLayout(1, 2, 14, 0));
        pnlHaiO.setOpaque(false);

        // Yêu cầu ban đầu
        JPanel oYeuCau = new JPanel(new BorderLayout(0, 4));
        oYeuCau.setOpaque(false);
        oYeuCau.add(UI.label("Yêu cầu ban đầu & tình trạng xe:", Font.BOLD, 11, Theme.MUTED), BorderLayout.NORTH);
        txtYeuCauKhach.setFont(Theme.font(Font.PLAIN, 12));
        txtYeuCauKhach.setLineWrap(true);
        txtYeuCauKhach.setWrapStyleWord(true);
        txtYeuCauKhach.setEditable(false);
        txtYeuCauKhach.setBackground(new Color(0xF8FAFC));
        txtYeuCauKhach.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane spYc = new JScrollPane(txtYeuCauKhach);
        spYc.setPreferredSize(new Dimension(0, 64));
        spYc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        oYeuCau.add(spYc, BorderLayout.CENTER);

        // Kết luận kiểm tra
        JPanel oKetLuan = new JPanel(new BorderLayout(0, 4));
        oKetLuan.setOpaque(false);
        oKetLuan.add(UI.label("Kết luận kiểm tra (Chẩn đoán KTV) *:", Font.BOLD, 11, Theme.NAVY), BorderLayout.NORTH);
        txtKetLuanKiemTra.setFont(Theme.font(Font.PLAIN, 12));
        txtKetLuanKiemTra.setLineWrap(true);
        txtKetLuanKiemTra.setWrapStyleWord(true);
        txtKetLuanKiemTra.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane spKl = new JScrollPane(txtKetLuanKiemTra);
        spKl.setPreferredSize(new Dimension(0, 64));
        spKl.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        oKetLuan.add(spKl, BorderLayout.CENTER);

        pnlHaiO.add(oYeuCau);
        pnlHaiO.add(oKetLuan);
        pnlDau.add(pnlHaiO, BorderLayout.CENTER);
        cardPhai.add(pnlDau, BorderLayout.NORTH);

        // 2. Thanh chọn dịch vụ & phụ tùng + Bảng hạng mục đề xuất
        JPanel pnlGiua = new JPanel(new BorderLayout(0, 10));
        pnlGiua.setOpaque(false);
        pnlGiua.add(taoThanhChonHangMuc(), BorderLayout.NORTH);
        pnlGiua.add(taoBangHangMuc(), BorderLayout.CENTER);
        cardPhai.add(pnlGiua, BorderLayout.CENTER);

        // 3. Chân card: Tổng chi phí dự kiến + Nút Gửi kết quả kiểm tra
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));

        JPanel pnlTong = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlTong.setOpaque(false);
        pnlTong.add(UI.label("Tổng chi phí dự kiến (Báo giá):", Font.BOLD, 13, Theme.NAVY));
        pnlTong.add(lblTongChiPhiDuKien);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlBtns.setOpaque(false);
        btnGuiKetQua.setPreferredSize(new Dimension(250, 36));
        pnlBtns.add(btnGuiKetQua);

        footer.add(pnlTong, BorderLayout.WEST);
        footer.add(pnlBtns, BorderLayout.EAST);
        cardPhai.add(footer, BorderLayout.SOUTH);

        return cardPhai;
    }

    private JPanel taoThanhChonHangMuc() {
        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);
        wrap.add(UI.label("+ CHỌN HẠNG MỤC DỊCH VỤ & PHỤ TÙNG ĐỀ XUẤT BÁO GIÁ:",
                Font.BOLD, 12, Theme.NAVY), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);

        // Cụm dịch vụ
        JPanel cumDv = new JPanel(new BorderLayout(6, 0));
        cumDv.setOpaque(false);
        cbDichVu.setPreferredSize(new Dimension(0, 34));
        spSoLuongDV.setPreferredSize(new Dimension(54, 34));
        btnThemDichVu.setPreferredSize(new Dimension(74, 34));
        JPanel subDv = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        subDv.setOpaque(false);
        subDv.add(spSoLuongDV);
        subDv.add(btnThemDichVu);
        cumDv.add(cbDichVu, BorderLayout.CENTER);
        cumDv.add(subDv, BorderLayout.EAST);

        // Cụm phụ tùng
        JPanel cumPt = new JPanel(new BorderLayout(6, 0));
        cumPt.setOpaque(false);
        cbPhuTung.setPreferredSize(new Dimension(0, 34));
        spSoLuongPT.setPreferredSize(new Dimension(54, 34));
        btnThemPhuTung.setPreferredSize(new Dimension(74, 34));
        JPanel subPt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        subPt.setOpaque(false);
        subPt.add(spSoLuongPT);
        subPt.add(btnThemPhuTung);
        cumPt.add(cbPhuTung, BorderLayout.CENTER);
        cumPt.add(subPt, BorderLayout.EAST);

        grid.add(cumDv);
        grid.add(cumPt);
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JScrollPane taoBangHangMuc() {
        tblHangMuc.setRowHeight(36);
        tblHangMuc.setShowVerticalLines(true);
        tblHangMuc.getTableHeader().setPreferredSize(new Dimension(0, 34));

        TableColumnModel cm = tblHangMuc.getColumnModel();
        cm.getColumn(0).setPreferredWidth(85);
        cm.getColumn(1).setPreferredWidth(95);
        cm.getColumn(2).setPreferredWidth(230);
        cm.getColumn(3).setPreferredWidth(48);
        cm.getColumn(4).setPreferredWidth(95);
        cm.getColumn(5).setPreferredWidth(110);
        cm.getColumn(6).setPreferredWidth(56);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer rightBold = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setFont(Theme.font(Font.BOLD, 12));
                return comp;
            }
        };
        rightBold.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer delRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setForeground(MAU_DO_XOA);
                lbl.setFont(Theme.font(Font.BOLD, 11));
                lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return lbl;
            }
        };

        cm.getColumn(1).setCellRenderer(center);
        cm.getColumn(3).setCellRenderer(center);
        cm.getColumn(4).setCellRenderer(right);
        cm.getColumn(5).setCellRenderer(rightBold);
        cm.getColumn(6).setCellRenderer(delRenderer);

        JScrollPane sp = new JScrollPane(tblHangMuc);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(0, 210));
        return sp;
    }

    private void taiLaiDanhMuc() {
        cbDichVu.removeAllItems();
        cbDichVu.addItem(new DichVuOption(null));
        try {
            for (DichVu dv : dichVuDao.findActive()) {
                cbDichVu.addItem(new DichVuOption(dv));
            }
        } catch (Exception ex) {
            Msg.error(this, "Không thể tải danh mục dịch vụ: " + ex.getMessage());
        }

        cbPhuTung.removeAllItems();
        cbPhuTung.addItem(new PhuTungOption(null));
        try {
            for (PhuTung pt : phuTungDao.findAll()) {
                cbPhuTung.addItem(new PhuTungOption(pt));
            }
        } catch (Exception ex) {
            Msg.error(this, "Không thể tải danh mục phụ tùng: " + ex.getMessage());
        }
    }

    public void taiLaiDanhSachXe(String maPhieuUuTien) {
        danhSachXeGoc.clear();
        String maKtv = Session.maNV();
        if (maKtv == null || maKtv.isBlank()) {
            locDanhSachXe(null);
            return;
        }
        try {
            List<CongViecKTVDao.TicketRow> all = congViecDao.findByTechnician(maKtv);
            for (CongViecKTVDao.TicketRow r : all) {
                if (DANG_KIEM_TRA.equals(r.trangThai()) || CHO_BAO_GIA.equals(r.trangThai())) {
                    danhSachXeGoc.add(r);
                }
            }
        } catch (Exception ex) {
            Msg.error(this, "Không thể tải danh sách xe kiểm tra: " + ex.getMessage());
        }
        locDanhSachXe(maPhieuUuTien);
    }

    private void locDanhSachXe(String maPhieuUuTien) {
        String kw = txtTimKiemXe.getText() == null ? "" : txtTimKiemXe.getText().trim().toLowerCase(Locale.ROOT);
        danhSachXeHienThi.clear();
        int demKiemTra = 0;
        int demBaoGia = 0;

        for (CongViecKTVDao.TicketRow r : danhSachXeGoc) {
            if (DANG_KIEM_TRA.equals(r.trangThai())) demKiemTra++;
            else if (CHO_BAO_GIA.equals(r.trangThai())) demBaoGia++;

            if (kw.isEmpty()
                    || (r.bienSo() != null && r.bienSo().toLowerCase(Locale.ROOT).contains(kw))
                    || (r.maPhieuSC() != null && r.maPhieuSC().toLowerCase(Locale.ROOT).contains(kw))
                    || (r.thongTinXe() != null && r.thongTinXe().toLowerCase(Locale.ROOT).contains(kw))) {
                danhSachXeHienThi.add(r);
            }
        }

        lblBadgeDangKiemTra.setText("Đang kiểm tra: " + demKiemTra + " xe");
        lblBadgeDaGuiBaoGia.setText("Đã gửi báo giá: " + demBaoGia + " xe");
        lblTongSoXe.setText("Tổng: " + danhSachXeHienThi.size() + " xe trong danh sách");

        loadingSelection = true;
        try {
            modelBangXe.setRowCount(0);
            int targetIdx = -1;
            String oldId = maPhieuUuTien != null ? maPhieuUuTien : (xeDangChon != null ? xeDangChon.maPhieuSC() : null);
            for (int i = 0; i < danhSachXeHienThi.size(); i++) {
                CongViecKTVDao.TicketRow r = danhSachXeHienThi.get(i);
                String dongXe = r.thongTinXe() != null && r.thongTinXe().contains("·")
                        ? r.thongTinXe().substring(0, r.thongTinXe().indexOf('·')).trim()
                        : (r.thongTinXe() != null ? r.thongTinXe() : "—");
                String henTra = r.thoiGianDuKien() != null ? r.thoiGianDuKien().format(SHORT_DT) : "—";
                String ttHien = CHO_BAO_GIA.equals(r.trangThai()) ? "Đã gửi báo giá" : "Đang kiểm tra";
                modelBangXe.addRow(new Object[]{r.bienSo(), dongXe, henTra, ttHien});
                if (oldId != null && oldId.equals(r.maPhieuSC())) {
                    targetIdx = i;
                }
            }
            if (targetIdx < 0 && !danhSachXeHienThi.isEmpty()) targetIdx = 0;
            if (targetIdx >= 0) {
                tblXe.setRowSelectionInterval(targetIdx, targetIdx);
                chonXe(danhSachXeHienThi.get(targetIdx));
            } else {
                chonXe(null);
            }
        } finally {
            loadingSelection = false;
        }
    }

    private void chonXe(CongViecKTVDao.TicketRow row) {
        this.xeDangChon = row;
        danhSachHangMuc.clear();
        modelHangMuc.setRowCount(0);

        if (row == null) {
            lblBienSoXe.setText("—");
            lblMaTiepNhanPill.setText("[—]");
            lblDongXe.setText("—");
            lblKTVPhuTrach.setText("• KTV Khám: —");
            badgeTrangThaiXe.setStatus("—");
            lblOdoXe.setText("Odo: 0 km");
            txtYeuCauKhach.setText("");
            txtKetLuanKiemTra.setText("");
            lblTongChiPhiDuKien.setText("0 đ");
            capNhatTrangThaiNut(false);
            return;
        }

        lblBienSoXe.setText(row.bienSo());
        lblMaTiepNhanPill.setText("[" + row.maPhieuSC() + "]");
        lblDongXe.setText(row.thongTinXe() != null ? row.thongTinXe() : "—");
        String tenKtv = Session.user() != null ? Session.user().hoTen() : Session.maNV();
        lblKTVPhuTrach.setText("• KTV Khám: " + (tenKtv != null ? tenKtv : "—"));
        badgeTrangThaiXe.setStatus(row.trangThai());
        lblOdoXe.setText(String.format("Odo: %,.0f km", row.odo()));

        String yc = "Yêu cầu khách: " + (row.yeuCauKhachHang() != null ? row.yeuCauKhachHang() : "—")
                + "\nTình trạng tiếp nhận: " + (row.tinhTrangBanDau() != null ? row.tinhTrangBanDau() : "—");
        txtYeuCauKhach.setText(yc);
        txtKetLuanKiemTra.setText(row.ghiChuKyThuat() != null ? row.ghiChuKyThuat() : "");

        napHangMucTuPhieu(row.maPhieuSC());
        capNhatTrangThaiNut(DANG_KIEM_TRA.equals(row.trangThai()));
    }

    private void napHangMucTuPhieu(String maPhieu) {
        danhSachHangMuc.clear();
        modelHangMuc.setRowCount(0);
        double tong = 0;
        try {
            PhieuTiepNhanSuaChua full = phieuBus.layThongTinPhieu(maPhieu);
            if (full != null) {
                if (full.getChiTietDichVu() != null) {
                    for (ChiTietDichVu ct : full.getChiTietDichVu()) {
                        DichVu dv = ct.getDichVu();
                        if (dv != null) {
                            double tt = ct.getThanhTien();
                            tong += tt;
                            danhSachHangMuc.add(new HangMucItem(
                                    true, dv.getMaDichVu(), dv.getTenDichVu(),
                                    ct.getSoLuong(), ct.getDonGiaThucHien(), tt));
                        }
                    }
                }
                if (full.getChiTietLinhKien() != null) {
                    for (ChiTietLinhKien ct : full.getChiTietLinhKien()) {
                        PhuTung pt = ct.getPhuTung();
                        if (pt != null) {
                            double tt = ct.getThanhTien();
                            tong += tt;
                            danhSachHangMuc.add(new HangMucItem(
                                    false, pt.getMaPhuTung(), pt.getTenPhuTung(),
                                    ct.getSoLuong(), ct.getDonGiaXuat(), tt));
                        }
                    }
                }
            }
        } catch (Exception ex) {
            Msg.error(this, "Không thể nạp chi tiết hạng mục: " + ex.getMessage());
        }

        for (HangMucItem item : danhSachHangMuc) {
            modelHangMuc.addRow(new Object[]{
                    item.laDichVu() ? "Dịch vụ" : "Phụ tùng",
                    item.ma(),
                    item.ten(),
                    item.soLuong(),
                    Fmt.money(item.donGia()),
                    Fmt.money(item.thanhTien()),
                    DANG_KIEM_TRA.equals(xeDangChon != null ? xeDangChon.trangThai() : "") ? "Xóa" : "—"
            });
        }
        lblTongChiPhiDuKien.setText(Fmt.money(tong));
    }

    private void capNhatTrangThaiNut(boolean editable) {
        txtKetLuanKiemTra.setEditable(editable);
        cbDichVu.setEnabled(editable);
        spSoLuongDV.setEnabled(editable);
        btnThemDichVu.setEnabled(editable);
        cbPhuTung.setEnabled(editable);
        spSoLuongPT.setEnabled(editable);
        btnThemPhuTung.setEnabled(editable);
        btnGuiKetQua.setEnabled(editable);
        btnLichSuXe.setEnabled(xeDangChon != null);
    }

    private void themDichVu() {
        if (xeDangChon == null || !DANG_KIEM_TRA.equals(xeDangChon.trangThai())) return;
        DichVuOption opt = (DichVuOption) cbDichVu.getSelectedItem();
        if (opt == null || opt.dv == null) {
            Msg.error(this, "Vui lòng chọn dịch vụ cần đề xuất.");
            return;
        }
        int sl = (int) spSoLuongDV.getValue();
        try {
            phieuBus.themDichVu(xeDangChon.maPhieuSC(), opt.dv.getMaDichVu(), sl, "KTV đề xuất kiểm tra");
            spSoLuongDV.setValue(1);
            napHangMucTuPhieu(xeDangChon.maPhieuSC());
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void themPhuTung() {
        if (xeDangChon == null || !DANG_KIEM_TRA.equals(xeDangChon.trangThai())) return;
        PhuTungOption opt = (PhuTungOption) cbPhuTung.getSelectedItem();
        if (opt == null || opt.pt == null) {
            Msg.error(this, "Vui lòng chọn phụ tùng cần đề xuất.");
            return;
        }
        int sl = (int) spSoLuongPT.getValue();
        if (sl > opt.pt.getSoLuongTon()) {
            Msg.error(this, "Số lượng đề xuất (" + sl + ") vượt tồn kho hiện tại (" + opt.pt.getSoLuongTon() + ").");
            return;
        }
        try {
            phieuBus.themLinhKien(xeDangChon.maPhieuSC(), opt.pt.getMaPhuTung(), sl, "KTV đề xuất kiểm tra");
            spSoLuongPT.setValue(1);
            taiLaiDanhMuc();
            napHangMucTuPhieu(xeDangChon.maPhieuSC());
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void xoaHangMuc(int rowIdx) {
        if (xeDangChon == null || !DANG_KIEM_TRA.equals(xeDangChon.trangThai())) return;
        if (rowIdx < 0 || rowIdx >= danhSachHangMuc.size()) return;
        HangMucItem item = danhSachHangMuc.get(rowIdx);
        String msg = item.laDichVu()
                ? "Bỏ dịch vụ '" + item.ten() + "' khỏi đề xuất kiểm tra?"
                : "Bỏ phụ tùng '" + item.ten() + "' khỏi đề xuất? Tồn kho sẽ được hoàn lại.";
        if (!Msg.confirm(this, msg)) return;

        try {
            if (item.laDichVu()) {
                phieuBus.xoaDichVu(xeDangChon.maPhieuSC(), item.ma());
            } else {
                phieuBus.xoaLinhKien(xeDangChon.maPhieuSC(), item.ma());
                taiLaiDanhMuc();
            }
            napHangMucTuPhieu(xeDangChon.maPhieuSC());
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void guiKetQuaChoTiepNhan() {
        if (xeDangChon == null || !DANG_KIEM_TRA.equals(xeDangChon.trangThai())) return;
        String kl = txtKetLuanKiemTra.getText() == null ? "" : txtKetLuanKiemTra.getText().trim();
        if (kl.isEmpty()) {
            Msg.error(this, "Vui lòng nhập kết luận kiểm tra / chẩn đoán trước khi gửi báo giá.");
            txtKetLuanKiemTra.requestFocusInWindow();
            return;
        }
        if (danhSachHangMuc.isEmpty()) {
            Msg.error(this, "Vui lòng thêm ít nhất 1 dịch vụ hoặc phụ tùng đề xuất trước khi gửi báo giá.");
            return;
        }
        if (!Msg.confirm(this,
                "Hoàn tất kiểm tra xe [" + xeDangChon.bienSo() + "] và gửi kết quả đề xuất báo giá cho Tiếp nhận viên?\n"
                        + "Phiếu sẽ chuyển sang trạng thái Chờ xác nhận báo giá.")) {
            return;
        }
        String maPhieu = xeDangChon.maPhieuSC();
        try {
            if (!congViecDao.sendQuoteFromInspection(maPhieu, Session.maNV(), kl)) {
                throw new SQLException("Không thể gửi báo giá. Kiểm tra lại trạng thái phiếu.");
            }
            Msg.info(this, "Đã gửi kết quả kiểm tra & đề xuất báo giá thành công!");
            taiLaiDanhSachXe(maPhieu);
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void xemLichSuXe() {
        if (xeDangChon == null) return;
        try {
            List<CongViecKTVDao.HistoryRow> rows = congViecDao.findVehicleHistory(
                    xeDangChon.bienSo(), xeDangChon.maPhieuSC());
            StringBuilder sb = new StringBuilder("LỊCH SỬ SỬA CHỮA XE ").append(xeDangChon.bienSo()).append("\n\n");
            if (rows.isEmpty()) {
                sb.append("Chưa có phiếu sửa chữa trước đó trong CSDL.");
            } else {
                for (CongViecKTVDao.HistoryRow r : rows) {
                    sb.append(r.maPhieuSC()).append(" · ").append(r.trangThai()).append(" · ")
                            .append(r.thoiGian() != null ? r.thoiGian().format(SHORT_DT) : "—").append("\n")
                            .append("Yêu cầu: ").append(r.yeuCau() != null ? r.yeuCau() : "—").append("\n\n");
                }
            }
            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(Theme.font(Font.PLAIN, 13));
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(520, 280));
            JOptionPane.showMessageDialog(this, sp, "Lịch sử xe " + xeDangChon.bienSo(), JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) {
            Msg.error(this, "Không thể tải lịch sử xe: " + ex.getMessage());
        }
    }

    @Override
    public void onShow() {
        Object payload = Navigator.consumePayload();
        String target = payload instanceof String s ? s : (xeDangChon != null ? xeDangChon.maPhieuSC() : null);
        taiLaiDanhMuc();
        taiLaiDanhSachXe(target);
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnLamMoiXe.addActionListener(e -> {
            taiLaiDanhMuc();
            taiLaiDanhSachXe(null);
        });

        txtTimKiemXe.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { locDanhSachXe(null); }
            @Override public void removeUpdate(DocumentEvent e) { locDanhSachXe(null); }
            @Override public void changedUpdate(DocumentEvent e) { locDanhSachXe(null); }
        });

        tblXe.getSelectionModel().addListSelectionListener(e -> {
            if (loadingSelection || e.getValueIsAdjusting()) return;
            int row = tblXe.getSelectedRow();
            if (row >= 0 && row < danhSachXeHienThi.size()) {
                chonXe(danhSachXeHienThi.get(row));
            }
        });

        tblHangMuc.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int col = tblHangMuc.columnAtPoint(e.getPoint());
                int row = tblHangMuc.rowAtPoint(e.getPoint());
                if (col == 6 && row >= 0) {
                    xoaHangMuc(row);
                }
            }
        });

        btnLichSuXe.addActionListener(e -> xemLichSuXe());
        btnThemDichVu.addActionListener(e -> themDichVu());
        btnThemPhuTung.addActionListener(e -> themPhuTung());
        btnGuiKetQua.addActionListener(e -> guiKetQuaChoTiepNhan());
    }

    private static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(Theme.font(Font.BOLD, 11));
        b.setForeground(Theme.INFO);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JButton solidButton(String text, Color bg) {
        Color hover = bg.equals(MAU_CAM) ? MAU_CAM_HOVER : bg.darker();
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = isEnabled() ? (getModel().isRollover() ? hover : bg) : new Color(0xCBD5E1);
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.font(Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static final class PillBadge extends JLabel {
        private final Color bg;
        private final Color border;

        PillBadge(String text, Color bg, Color border, Color fg) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            this.border = border;
            setFont(Theme.font(Font.BOLD, 12));
            setForeground(fg);
            setBorder(new EmptyBorder(6, 12, 6, 12));
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16);
            g2.setColor(bg);
            g2.fill(r);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(r);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

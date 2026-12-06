package gui.panel;

import dao.CongViecKTVDao;
import gui.Navigator;
import gui.Screen;
import gui.component.BasePanel;
import gui.component.Msg;
import gui.component.StatusBadge;
import gui.component.Theme;
import gui.component.UI;
import util.RoundedPanel;
import util.Session;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình Ca sửa chữa & Phân công kỹ thuật dành cho Kỹ thuật viên.
 * Hỗ trợ nhiều KTV cùng phụ trách các dịch vụ khác nhau trên cùng một xe:
 * mỗi dòng là một hạng mục dịch vụ được phân công riêng cho KTV đăng nhập.
 */
public final class CongViecKTVPanel extends BasePanel {

    private static final String DANG_KIEM_TRA = "Đang kiểm tra";
    private static final String CHO_BAO_GIA = "Chờ xác nhận báo giá";
    private static final String CHO_SUA = "Chờ sửa chữa";
    private static final String DANG_SUA_CHUA = "Đang sửa chữa";
    private static final String CHO_LINH_KIEN = "Chờ linh kiện";
    private static final String HOAN_THANH = "Hoàn thành";
    private static final String DA_HUY = "Đã hủy";

    private static final Color MAU_CAM = new Color(0xEA6A1F);
    private static final Color MAU_CAM_HOVER = new Color(0xD45A10);
    private static final Color MAU_XANH_LA = new Color(0x10B981);
    private static final Color MAU_XANH_LA_HOVER = new Color(0x059669);

    private static final DateTimeFormatter SHORT_DT = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final CongViecKTVDao congViecDao = new CongViecKTVDao();

    // Dữ liệu từng dịch vụ được phân công cho KTV
    private final List<CongViecKTVDao.ServiceTaskRow> dsGoc = new ArrayList<>();
    private final List<CongViecKTVDao.ServiceTaskRow> dsHienThi = new ArrayList<>();
    private CongViecKTVDao.ServiceTaskRow caDangChon;
    private boolean loadingSelection;

    private static final int PAGE_SIZE = 6;

    // Header
    private final JButton btnLamMoi = UI.secondaryButton("Làm mới");

    // Thanh tìm kiếm & lọc
    private final JTextField txtTimKiem = new JTextField();
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{
            "Đang sửa & Chờ sửa",
            "Tất cả trạng thái",
            DANG_KIEM_TRA,
            CHO_BAO_GIA,
            CHO_SUA,
            DANG_SUA_CHUA,
            CHO_LINH_KIEN,
            HOAN_THANH,
            DA_HUY
    });
    private final JComboBox<String> cboNgay = new JComboBox<>(new String[]{
            "Tất cả ngày", "Hôm nay", "7 ngày gần đây"
    });
    private final JLabel lblHienThiSoPhieu = UI.label("Hiển thị 0 ca việc", Font.BOLD, 12, Theme.NAVY);

    // Bảng: CÔNG VIỆC PHÂN CÔNG CỦA TÔI + Phân trang (6 dòng/trang)
    private final DefaultTableModel modelBangPhanCong = UI.readOnlyModel(
            "STT", "Mã Phiếu", "Biển Số Xe", "Mẫu Xe", "Hạng Mục Được Giao", "Thời Gian", "Trạng Thái");
    private final JTable tblPhanCong = UI.table(modelBangPhanCong);
    private int currentPage = 1;
    private int totalPages = 1;
    private final JLabel lblTrangInfo = UI.muted("Trang 1 / 1");
    private final JButton btnTrangDau = UI.secondaryButton("«");
    private final JButton btnTrangTruoc = UI.secondaryButton("‹ Trước");
    private final JLabel lblSoTrang = UI.label("1 / 1", Font.BOLD, 12, Theme.NAVY);
    private final JButton btnTrangSau = UI.secondaryButton("Sau ›");
    private final JButton btnTrangCuoi = UI.secondaryButton("»");

    // Khung phải: Chi tiết & Cập nhật tiến độ
    private final JLabel lblMaPhieuChiTiet = UI.label("PHIẾU: —", Font.BOLD, 15, Theme.NAVY);
    private final StatusBadge badgeTrangThaiChiTiet = new StatusBadge("CHƯA CHỌN");
    private final JLabel lblBienSoChiTiet = UI.label("—", Font.BOLD, 12, Theme.NAVY);
    private final JLabel lblMauXeChiTiet = UI.label("—", Font.BOLD, 12, Theme.NAVY);
    private final JLabel lblHangMucDuocGiao = UI.label("Hạng mục được giao: —", Font.BOLD, 12, Theme.INFO);
    private final JTextArea txtTrieuChungBanDau = new JTextArea();
    private final JButton btnMoKiemTraBaoGia = UI.primaryButton("Kiểm tra & Đề xuất báo giá →");
    private final JTextArea txtKetLuanChanDoan = new JTextArea();

    private final JButton btnBatDauSua = solidButton("Bắt đầu sửa", MAU_CAM, MAU_CAM_HOVER);
    private final JButton btnChoLinhKien = UI.secondaryButton("Chờ linh kiện");
    private final JButton btnHoanThanhSua = solidButton("Hoàn thành", MAU_XANH_LA, MAU_XANH_LA_HOVER);

    private final JTextArea txtGhiChuThiCong = new JTextArea();
    private final JButton btnLuuGhiChu = UI.secondaryButton("Lưu");
    private final JButton btnTuyChonGhiChu = solidButton("...", Theme.NAVY, Theme.NAVY_LIGHT);

    private final JButton btnYeuCauPhuTung = linkButton("+ Yêu cầu xuất kho");
    private final DefaultTableModel modelBangPhuTung = UI.readOnlyModel(
            "#", "Tên Phụ Tùng", "Mã PT", "SL", "Trạng Thái");
    private final JTable tblPhuTungSuDung = UI.table(modelBangPhuTung);

    public CongViecKTVPanel() {
        super("KỸ THUẬT VIÊN · CA SỬA CHỮA",
                "Ca sửa chữa & phân công kỹ thuật",
                "Theo dõi hạng mục dịch vụ được giao riêng cho bạn, chẩn đoán và cập nhật tiến độ.");

        String name = Session.user() == null ? "Kỹ thuật viên" : Session.user().hoTen();
        setHeader("KỸ THUẬT VIÊN · CA SỬA CHỮA",
                "Ca sửa chữa & phân công kỹ thuật",
                name + " · Theo dõi các dịch vụ được phân công cho bạn và cập nhật tiến độ thực hiện.");

        actions.add(btnLamMoi);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);

        JPanel thanhLoc = taoThanhTimKiemVaLoc();
        root.add(thanhLoc, BorderLayout.NORTH);

        JPanel vungDoc = new JPanel();
        vungDoc.setOpaque(false);
        vungDoc.setLayout(new BoxLayout(vungDoc, BoxLayout.Y_AXIS));

        JPanel khungBang = taoBangPhieuPhanCong();
        khungBang.setAlignmentX(LEFT_ALIGNMENT);
        vungDoc.add(khungBang);
        vungDoc.add(Box.createVerticalStrut(14));

        JPanel khungChiTiet = taoKhungChiTietVaTienDo();
        khungChiTiet.setAlignmentX(LEFT_ALIGNMENT);
        vungDoc.add(khungChiTiet);

        root.add(vungDoc, BorderLayout.CENTER);
        body.add(root, BorderLayout.CENTER);

        initEvents();
        lamMoiDuLieu(null);
    }

    private JPanel taoTheChiSo(String tieuDe, JLabel lblGiaTri, String phuDe, Color mauPhuDe) {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.setPreferredSize(new Dimension(0, 98));

        JLabel lblT = UI.label(tieuDe, Font.BOLD, 12, Theme.MUTED);
        JLabel lblSub = UI.label(phuDe, Font.PLAIN, 11, mauPhuDe);

        card.add(lblT, BorderLayout.NORTH);
        card.add(lblGiaTri, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    private JPanel taoThanhTimKiemVaLoc() {
        RoundedPanel thanh = new RoundedPanel(12, Color.WHITE);
        thanh.setLayout(new BorderLayout(12, 0));
        thanh.setBorder(new EmptyBorder(10, 14, 10, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        txtTimKiem.setFont(Theme.font(Font.PLAIN, 12));
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo biển số, mã phiếu, dịch vụ, khách...");
        txtTimKiem.setPreferredSize(new Dimension(250, 34));

        cboTrangThai.setFont(Theme.font(Font.PLAIN, 12));
        cboTrangThai.setPreferredSize(new Dimension(165, 34));

        cboNgay.setFont(Theme.font(Font.PLAIN, 12));
        cboNgay.setPreferredSize(new Dimension(135, 34));

        left.add(txtTimKiem);
        left.add(UI.label("Trạng thái:", Font.BOLD, 12, Theme.TEXT));
        left.add(cboTrangThai);
        left.add(UI.label("Ngày:", Font.BOLD, 12, Theme.TEXT));
        left.add(cboNgay);

        thanh.add(left, BorderLayout.WEST);
        thanh.add(lblHienThiSoPhieu, BorderLayout.EAST);
        return thanh;
    }

    private JPanel taoBangPhieuPhanCong() {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UI.label("CÔNG VIỆC PHÂN CÔNG CỦA TÔI", Font.BOLD, 14, Theme.NAVY), BorderLayout.WEST);
        card.add(head, BorderLayout.NORTH);

        tblPhanCong.setRowHeight(38);
        tblPhanCong.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhanCong.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tblPhanCong.setShowVerticalLines(true);
        tblPhanCong.getTableHeader().setPreferredSize(new Dimension(0, 34));

        int[] colWidths = {48, 150, 105, 150, 260, 105, 145};
        for (int i = 0; i < colWidths.length; i++) {
            tblPhanCong.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblPhanCong.getColumnModel().getColumn(0).setCellRenderer(center);

        tblPhanCong.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setFont(Theme.font(Font.BOLD, 12));
                return comp;
            }
        });

        tblPhanCong.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String text = v != null ? v.toString() : "";
                StatusBadge badge = new StatusBadge(text);
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
                p.setBackground(s ? Theme.YELLOW_SOFT : Color.WHITE);
                p.add(badge);
                return p;
            }
        });

        JScrollPane sp = new JScrollPane(tblPhanCong);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.setPreferredSize(new Dimension(0, 268));
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);

        JPanel pPhanTrang = new JPanel(new BorderLayout());
        pPhanTrang.setOpaque(false);
        pPhanTrang.add(lblTrangInfo, BorderLayout.WEST);

        JPanel pNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pNav.setOpaque(false);
        for (JButton b : new JButton[]{btnTrangDau, btnTrangTruoc, btnTrangSau, btnTrangCuoi}) {
            b.setPreferredSize(new Dimension(b.getText().length() <= 2 ? 42 : 76, 30));
        }
        pNav.add(btnTrangDau);
        pNav.add(btnTrangTruoc);
        pNav.add(lblSoTrang);
        pNav.add(btnTrangSau);
        pNav.add(btnTrangCuoi);
        pPhanTrang.add(pNav, BorderLayout.EAST);
        card.add(pPhanTrang, BorderLayout.SOUTH);

        return card;
    }

    private JPanel taoKhungChiTietVaTienDo() {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel noiDung = new JPanel();
        noiDung.setOpaque(false);
        noiDung.setLayout(new BoxLayout(noiDung, BoxLayout.Y_AXIS));

        JPanel dau = new JPanel(new BorderLayout(8, 0));
        dau.setOpaque(false);
        dau.setAlignmentX(LEFT_ALIGNMENT);
        dau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel traiDau = new JPanel();
        traiDau.setOpaque(false);
        traiDau.setLayout(new BoxLayout(traiDau, BoxLayout.Y_AXIS));
        traiDau.add(lblMaPhieuChiTiet);
        traiDau.add(UI.label("Chi tiết hạng mục & cập nhật tiến độ thi công", Font.PLAIN, 11, Theme.MUTED));

        JPanel phaiDau = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        phaiDau.setOpaque(false);
        phaiDau.add(badgeTrangThaiChiTiet);

        dau.add(traiDau, BorderLayout.CENTER);
        dau.add(phaiDau, BorderLayout.EAST);
        noiDung.add(dau);
        noiDung.add(Box.createVerticalStrut(10));

        RoundedPanel khungXe = new RoundedPanel(8, new Color(0xF8FAFD));
        khungXe.borderColor(Theme.BORDER);
        khungXe.setLayout(new BorderLayout(8, 0));
        khungXe.setBorder(new EmptyBorder(8, 12, 8, 12));
        khungXe.setAlignmentX(LEFT_ALIGNMENT);
        khungXe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel xeTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        xeTrai.setOpaque(false);
        xeTrai.add(UI.label("Biển số:", Font.PLAIN, 11, Theme.MUTED));
        xeTrai.add(lblBienSoChiTiet);

        JPanel xePhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        xePhai.setOpaque(false);
        xePhai.add(UI.label("Xe:", Font.PLAIN, 11, Theme.MUTED));
        xePhai.add(lblMauXeChiTiet);

        khungXe.add(xeTrai, BorderLayout.WEST);
        khungXe.add(xePhai, BorderLayout.EAST);
        noiDung.add(khungXe);
        noiDung.add(Box.createVerticalStrut(8));

        lblHangMucDuocGiao.setAlignmentX(LEFT_ALIGNMENT);
        noiDung.add(lblHangMucDuocGiao);
        noiDung.add(Box.createVerticalStrut(10));

        noiDung.add(mucTieuDe("KIỂM TRA & CHẨN ĐOÁN LỖI XE"));
        noiDung.add(Box.createVerticalStrut(6));
        noiDung.add(nhanNho("Triệu chứng / yêu cầu ban đầu khi tiếp nhận:"));
        noiDung.add(Box.createVerticalStrut(4));

        txtTrieuChungBanDau.setEditable(false);
        txtTrieuChungBanDau.setBackground(new Color(0xF8FAFD));
        txtTrieuChungBanDau.setLineWrap(true);
        txtTrieuChungBanDau.setWrapStyleWord(true);
        txtTrieuChungBanDau.setFont(Theme.font(Font.PLAIN, 12));
        txtTrieuChungBanDau.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane spTc = new JScrollPane(txtTrieuChungBanDau);
        spTc.setAlignmentX(LEFT_ALIGNMENT);
        spTc.setPreferredSize(new Dimension(0, 48));
        spTc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        spTc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        noiDung.add(spTc);
        noiDung.add(Box.createVerticalStrut(8));

        btnMoKiemTraBaoGia.setAlignmentX(LEFT_ALIGNMENT);
        btnMoKiemTraBaoGia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnMoKiemTraBaoGia.setVisible(false);
        noiDung.add(btnMoKiemTraBaoGia);
        noiDung.add(Box.createVerticalStrut(8));

        noiDung.add(nhanNho("Kết luận chẩn đoán của KTV kiểm tra:"));
        noiDung.add(Box.createVerticalStrut(4));

        txtKetLuanChanDoan.setEditable(false);
        txtKetLuanChanDoan.setBackground(new Color(0xF8FAFD));
        txtKetLuanChanDoan.setLineWrap(true);
        txtKetLuanChanDoan.setWrapStyleWord(true);
        txtKetLuanChanDoan.setFont(Theme.font(Font.PLAIN, 12));
        txtKetLuanChanDoan.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane spKl = new JScrollPane(txtKetLuanChanDoan);
        spKl.setAlignmentX(LEFT_ALIGNMENT);
        spKl.setPreferredSize(new Dimension(0, 50));
        spKl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        spKl.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        noiDung.add(spKl);
        noiDung.add(Box.createVerticalStrut(12));

        noiDung.add(mucTieuDe("CẬP NHẬT TIẾN ĐỘ CA SỬA"));
        noiDung.add(Box.createVerticalStrut(8));

        JPanel hangNutTienDo = new JPanel(new GridLayout(1, 3, 8, 0));
        hangNutTienDo.setOpaque(false);
        hangNutTienDo.setAlignmentX(LEFT_ALIGNMENT);
        hangNutTienDo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        hangNutTienDo.add(btnBatDauSua);
        hangNutTienDo.add(btnChoLinhKien);
        hangNutTienDo.add(btnHoanThanhSua);
        noiDung.add(hangNutTienDo);
        noiDung.add(Box.createVerticalStrut(8));

        noiDung.add(nhanNho("Ghi chú thực hiện hạng mục:"));
        noiDung.add(Box.createVerticalStrut(4));

        JPanel dongGhiChu = new JPanel(new BorderLayout(6, 0));
        dongGhiChu.setOpaque(false);
        dongGhiChu.setAlignmentX(LEFT_ALIGNMENT);
        dongGhiChu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        txtGhiChuThiCong.setLineWrap(true);
        txtGhiChuThiCong.setWrapStyleWord(true);
        txtGhiChuThiCong.setFont(Theme.font(Font.PLAIN, 12));
        txtGhiChuThiCong.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane spGc = new JScrollPane(txtGhiChuThiCong);
        spGc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel cumNutGc = new JPanel(new GridLayout(1, 2, 4, 0));
        cumNutGc.setOpaque(false);
        btnLuuGhiChu.setPreferredSize(new Dimension(56, 36));
        btnTuyChonGhiChu.setPreferredSize(new Dimension(38, 36));
        cumNutGc.add(btnLuuGhiChu);
        cumNutGc.add(btnTuyChonGhiChu);

        JPanel wrapNutGc = new JPanel(new BorderLayout());
        wrapNutGc.setOpaque(false);
        wrapNutGc.add(cumNutGc, BorderLayout.NORTH);

        dongGhiChu.add(spGc, BorderLayout.CENTER);
        dongGhiChu.add(wrapNutGc, BorderLayout.EAST);
        noiDung.add(dongGhiChu);
        noiDung.add(Box.createVerticalStrut(12));

        JPanel dongVatTu = new JPanel(new BorderLayout());
        dongVatTu.setOpaque(false);
        dongVatTu.setAlignmentX(LEFT_ALIGNMENT);
        dongVatTu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        dongVatTu.add(mucTieuDe("VẬT TƯ & PHỤ TÙNG SỬ DỤNG"), BorderLayout.WEST);
        dongVatTu.add(btnYeuCauPhuTung, BorderLayout.EAST);
        noiDung.add(dongVatTu);
        noiDung.add(Box.createVerticalStrut(6));

        tblPhuTungSuDung.setRowHeight(30);
        tblPhuTungSuDung.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tblPhuTungSuDung.getColumnModel().getColumn(0).setMaxWidth(34);
        tblPhuTungSuDung.getColumnModel().getColumn(2).setPreferredWidth(70);
        tblPhuTungSuDung.getColumnModel().getColumn(3).setMaxWidth(45);
        tblPhuTungSuDung.getColumnModel().getColumn(4).setPreferredWidth(92);

        JScrollPane spPt = new JScrollPane(tblPhuTungSuDung);
        spPt.setPreferredSize(new Dimension(0, 120));
        spPt.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        spPt.getViewport().setBackground(Color.WHITE);

        card.add(noiDung, BorderLayout.NORTH);
        card.add(spPt, BorderLayout.CENTER);
        return card;
    }

    public void lamMoiDuLieu(String khoaUuTien) {
        String maKtv = Session.maNV();
        dsGoc.clear();
        if (maKtv != null && !maKtv.isBlank()) {
            try {
                dsGoc.addAll(congViecDao.findServiceTasksByTechnician(maKtv));
            } catch (Exception ex) {
                Msg.error(this, "Không thể tải dữ liệu phân công: " + ex.getMessage());
            }
        }
        apDungBoLoc(khoaUuTien);
    }

    private void apDungBoLoc(String khoaUuTien) {
        String kw = txtTimKiem.getText() == null ? "" : txtTimKiem.getText().trim().toLowerCase(Locale.ROOT);
        int ttIdx = cboTrangThai.getSelectedIndex();
        String ttLoc = ttIdx <= 1 ? null : (String) cboTrangThai.getSelectedItem();
        int ngayIdx = cboNgay.getSelectedIndex();
        LocalDate homNay = LocalDate.now();

        String oldKey = khoaUuTien != null ? khoaUuTien
                : (caDangChon != null ? caDangChon.khoaDong() : null);

        dsHienThi.clear();
        for (CongViecKTVDao.ServiceTaskRow r : dsGoc) {
            if (ttIdx == 0) {
                String tt = r.trangThaiDichVu();
                if (!DANG_SUA_CHUA.equals(tt) && !CHO_SUA.equals(tt)) continue;
            } else if (ttLoc != null && !ttLoc.equals(r.trangThaiDichVu())) {
                continue;
            }

            LocalDateTime moc = r.thoiGianTiepNhan();
            if (ngayIdx == 1) {
                if (moc == null || !moc.toLocalDate().equals(homNay)) continue;
            } else if (ngayIdx == 2) {
                if (moc == null || moc.toLocalDate().isBefore(homNay.minusDays(6))) continue;
            }

            if (!kw.isEmpty()) {
                String gop = (nullToEmpty(r.maPhieuSC()) + " " + nullToEmpty(r.bienSo()) + " "
                        + nullToEmpty(r.thongTinXe()) + " " + nullToEmpty(r.tenKhach()) + " "
                        + nullToEmpty(r.tenDichVu())).toLowerCase(Locale.ROOT);
                if (!gop.contains(kw)) continue;
            }
            dsHienThi.add(r);
        }

        lblHienThiSoPhieu.setText("Tổng: " + dsHienThi.size() + " công việc");
        totalPages = Math.max(1, (int) Math.ceil((double) dsHienThi.size() / PAGE_SIZE));

        if (khoaUuTien != null) {
            for (int i = 0; i < dsHienThi.size(); i++) {
                if (khoaUuTien.equals(dsHienThi.get(i).khoaDong())) {
                    currentPage = (i / PAGE_SIZE) + 1;
                    break;
                }
            }
        } else {
            currentPage = 1;
        }
        if (currentPage > totalPages) currentPage = totalPages;

        hienThiTrangHienTai(oldKey);
    }

    private void hienThiTrangHienTai(String preferredKey) {
        int total = dsHienThi.size();
        totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int from = (currentPage - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, total);

        loadingSelection = true;
        try {
            modelBangPhanCong.setRowCount(0);
            int targetRow = -1;
            for (int i = from; i < to; i++) {
                CongViecKTVDao.ServiceTaskRow r = dsHienThi.get(i);
                String mauXe = r.thongTinXe() != null && r.thongTinXe().contains("·")
                        ? r.thongTinXe().substring(0, r.thongTinXe().indexOf('·')).trim()
                        : nullToDash(r.thongTinXe());
                String tg = r.thoiGianDuKien() != null ? r.thoiGianDuKien().format(SHORT_DT)
                        : (r.thoiGianTiepNhan() != null ? r.thoiGianTiepNhan().format(SHORT_DT) : "—");
                String tenHm = r.tenDichVu() + (r.soLuong() > 1 ? " (x" + r.soLuong() + ")" : "");
                modelBangPhanCong.addRow(new Object[]{
                        i + 1,
                        r.maPhieuSC(),
                        r.bienSo(),
                        mauXe,
                        tenHm,
                        tg,
                        r.trangThaiDichVu()
                });
                if (preferredKey != null && preferredKey.equals(r.khoaDong())) {
                    targetRow = i - from;
                }
            }

            if (total == 0) {
                lblTrangInfo.setText("Không có công việc phù hợp");
            } else {
                lblTrangInfo.setText(String.format("Hiển thị %d–%d / %d công việc", from + 1, to, total));
            }
            lblSoTrang.setText(currentPage + " / " + totalPages);
            btnTrangDau.setEnabled(currentPage > 1);
            btnTrangTruoc.setEnabled(currentPage > 1);
            btnTrangSau.setEnabled(currentPage < totalPages);
            btnTrangCuoi.setEnabled(currentPage < totalPages);

            if (targetRow < 0 && to > from) targetRow = 0;
            if (targetRow >= 0) {
                tblPhanCong.setRowSelectionInterval(targetRow, targetRow);
                hienThiChiTiet(dsHienThi.get(from + targetRow));
            } else {
                hienThiChiTiet(null);
            }
        } finally {
            loadingSelection = false;
        }
    }

    private void hienThiChiTiet(CongViecKTVDao.ServiceTaskRow row) {
        this.caDangChon = row;
        modelBangPhuTung.setRowCount(0);

        if (row == null) {
            lblMaPhieuChiTiet.setText("PHIẾU: —");
            badgeTrangThaiChiTiet.setStatus("CHƯA CHỌN");
            lblBienSoChiTiet.setText("—");
            lblMauXeChiTiet.setText("—");
            lblHangMucDuocGiao.setText("Hạng mục được giao: —");
            txtTrieuChungBanDau.setText("");
            txtKetLuanChanDoan.setText("");
            txtGhiChuThiCong.setText("");
            btnMoKiemTraBaoGia.setVisible(false);
            capNhatNut(null, null);
            return;
        }

        lblMaPhieuChiTiet.setText("PHIẾU: " + row.maPhieuSC());
        badgeTrangThaiChiTiet.setStatus(row.trangThaiDichVu());
        lblBienSoChiTiet.setText(nullToDash(row.bienSo()));
        lblMauXeChiTiet.setText(nullToDash(row.thongTinXe()) + String.format(" · %,.0f km", row.odo()));

        String progressNote = row.tongDichVuTrenPhieu() > 0
                ? String.format(" · Tiến độ xe: %d/%d dịch vụ xong", row.soDichVuHoanTat(), row.tongDichVuTrenPhieu())
                : "";
        lblHangMucDuocGiao.setText("Hạng mục giao cho bạn: " + row.tenDichVu()
                + (row.soLuong() > 1 ? " (SL: " + row.soLuong() + ")" : "") + progressNote);

        String tc = "Yêu cầu: " + nullToDash(row.yeuCauKhachHang())
                + "\nTình trạng tiếp nhận: " + nullToDash(row.tinhTrangBanDau());
        txtTrieuChungBanDau.setText(tc);
        txtKetLuanChanDoan.setText(nullToEmpty(row.ghiChuKyThuat()));
        txtGhiChuThiCong.setText(!nullToEmpty(row.ghiChuDichVu()).isBlank()
                ? row.ghiChuDichVu() : nullToEmpty(row.ghiChuKyThuat()));

        btnMoKiemTraBaoGia.setVisible(DANG_KIEM_TRA.equals(row.trangThaiPhieu()));
        capNhatNut(row.trangThaiDichVu(), row.trangThaiPhieu());
        napBangVatTu(row.maPhieuSC());
    }

    private void napBangVatTu(String maPhieu) {
        modelBangPhuTung.setRowCount(0);
        int stt = 1;
        try {
            List<CongViecKTVDao.PartRow> xuatKhoRows = congViecDao.findPartsByRepair(maPhieu);
            for (CongViecKTVDao.PartRow p : xuatKhoRows) {
                modelBangPhuTung.addRow(new Object[]{
                        stt++,
                        p.tenPhuTung(),
                        p.maPhuTung(),
                        p.soLuongYeuCau() + " " + nullToEmpty(p.donViTinh()),
                        p.trangThaiPhieu()
                });
            }

            List<CongViecKTVDao.WorkItemRow> items = congViecDao.findWorkItems(maPhieu);
            for (CongViecKTVDao.WorkItemRow item : items) {
                if (item.maHangMuc() != null && item.maHangMuc().startsWith("PT:")) {
                    String maPt = item.maHangMuc().substring(3);
                    modelBangPhuTung.addRow(new Object[]{
                            stt++,
                            item.tenHangMuc(),
                            maPt,
                            item.soLuong(),
                            "Theo báo giá"
                    });
                }
            }
        } catch (Exception ex) {
            Msg.error(this, "Không thể nạp danh sách vật tư: " + ex.getMessage());
        }
    }

    private void capNhatNut(String ttDichVu, String ttPhieu) {
        boolean isEditable = ttDichVu != null && !HOAN_THANH.equals(ttDichVu) && !DA_HUY.equals(ttDichVu)
                && !CHO_BAO_GIA.equals(ttPhieu) && !DANG_KIEM_TRA.equals(ttPhieu);
        boolean canStart = isEditable && (CHO_SUA.equals(ttDichVu) || CHO_LINH_KIEN.equals(ttDichVu));
        boolean isRepairing = isEditable && DANG_SUA_CHUA.equals(ttDichVu);

        txtGhiChuThiCong.setEditable(isEditable);
        btnLuuGhiChu.setEnabled(isEditable);
        btnTuyChonGhiChu.setEnabled(isEditable);

        btnBatDauSua.setText(CHO_LINH_KIEN.equals(ttDichVu) ? "Tiếp tục sửa" : "Bắt đầu sửa");
        btnBatDauSua.setEnabled(canStart);
        btnChoLinhKien.setEnabled(isRepairing);
        btnHoanThanhSua.setEnabled(isRepairing);
        btnYeuCauPhuTung.setEnabled(isRepairing || CHO_LINH_KIEN.equals(ttDichVu));
    }

    private void xuLyBatDauSua() {
        if (caDangChon == null) return;
        String st = caDangChon.trangThaiDichVu();
        if (!(CHO_SUA.equals(st) || CHO_LINH_KIEN.equals(st))) return;
        String msg = CHO_LINH_KIEN.equals(st)
                ? "Tiếp tục thực hiện hạng mục '" + caDangChon.tenDichVu() + "' trên xe " + caDangChon.bienSo() + "?"
                : "Bắt đầu sửa hạng mục '" + caDangChon.tenDichVu() + "' trên xe " + caDangChon.bienSo() + "?";
        if (!Msg.confirm(this, msg)) return;

        String key = caDangChon.khoaDong();
        try {
            if (!congViecDao.startServiceTask(caDangChon.maPhieuSC(), caDangChon.maDichVu(), Session.maNV())) {
                throw new SQLException("Không thể chuyển trạng thái hạng mục sang Đang sửa chữa.");
            }
            Msg.info(this, "Hạng mục '" + caDangChon.tenDichVu() + "' đã chuyển sang Đang sửa chữa.");
            lamMoiDuLieu(key);
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void xuLyChoLinhKien() {
        if (caDangChon == null || !DANG_SUA_CHUA.equals(caDangChon.trangThaiDichVu())) return;
        if (!Msg.confirm(this, "Chuyển hạng mục '" + caDangChon.tenDichVu()
                + "' sang trạng thái Chờ linh kiện?")) return;

        String key = caDangChon.khoaDong();
        try {
            if (!congViecDao.markServiceTaskWaitingParts(caDangChon.maPhieuSC(), caDangChon.maDichVu(), Session.maNV())) {
                throw new SQLException("Không thể chuyển hạng mục sang Chờ linh kiện.");
            }
            Msg.info(this, "Đã chuyển hạng mục sang Chờ linh kiện.");
            lamMoiDuLieu(key);
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void xuLyHoanThanh() {
        if (caDangChon == null || !DANG_SUA_CHUA.equals(caDangChon.trangThaiDichVu())) return;
        String gcThiCong = txtGhiChuThiCong.getText() != null ? txtGhiChuThiCong.getText().trim() : "";
        if (gcThiCong.isEmpty()) {
            Msg.error(this, "Vui lòng nhập ghi chú kết quả thực hiện hạng mục trước khi báo hoàn thành.");
            txtGhiChuThiCong.requestFocusInWindow();
            return;
        }
        if (!Msg.confirm(this, "Xác nhận hoàn thành hạng mục '" + caDangChon.tenDichVu()
                + "' của xe " + caDangChon.bienSo() + "?")) return;

        String key = caDangChon.khoaDong();
        try {
            CongViecKTVDao.CompleteTaskResult res = congViecDao.completeServiceTask(
                    caDangChon.maPhieuSC(), caDangChon.maDichVu(), Session.maNV(), gcThiCong);
            if (!res.updated()) {
                throw new SQLException("Không thể cập nhật hoàn thành hạng mục này.");
            }
            String thongBao = res.ticketCompleted()
                    ? "Đã hoàn thành hạng mục '" + caDangChon.tenDichVu() + "'!\n"
                      + "Tất cả dịch vụ trên phiếu " + caDangChon.maPhieuSC()
                      + " đã xong — Phiếu chuyển sang Hoàn tất để Tiếp nhận lập hóa đơn."
                    : "Đã hoàn thành hạng mục '" + caDangChon.tenDichVu() + "'!\n"
                      + "Xe " + caDangChon.bienSo() + " vẫn còn " + res.remainingServices()
                      + " dịch vụ khác đang thực hiện.";
            Msg.info(this, thongBao);
            lamMoiDuLieu(key);
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void xuLyLuuGhiChu() {
        if (caDangChon == null) return;
        String gc = txtGhiChuThiCong.getText() != null ? txtGhiChuThiCong.getText().trim() : "";
        String key = caDangChon.khoaDong();
        try {
            if (!congViecDao.saveServiceTaskNote(caDangChon.maPhieuSC(), caDangChon.maDichVu(), Session.maNV(), gc)) {
                throw new SQLException("Không thể lưu ghi chú ở trạng thái hiện tại.");
            }
            Msg.info(this, "Đã lưu ghi chú cho hạng mục.");
            lamMoiDuLieu(key);
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    @Override
    public void onShow() {
        lamMoiDuLieu(caDangChon != null ? caDangChon.khoaDong() : null);
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnLamMoi.addActionListener(e -> lamMoiDuLieu(null));
        cboTrangThai.addActionListener(e -> apDungBoLoc(null));
        cboNgay.addActionListener(e -> apDungBoLoc(null));

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { apDungBoLoc(null); }
            @Override public void removeUpdate(DocumentEvent e) { apDungBoLoc(null); }
            @Override public void changedUpdate(DocumentEvent e) { apDungBoLoc(null); }
        });

        tblPhanCong.getSelectionModel().addListSelectionListener(e -> {
            if (loadingSelection || e.getValueIsAdjusting()) return;
            int row = tblPhanCong.getSelectedRow();
            int globalIdx = (currentPage - 1) * PAGE_SIZE + row;
            if (row >= 0 && globalIdx < dsHienThi.size()) {
                hienThiChiTiet(dsHienThi.get(globalIdx));
            }
        });

        btnTrangDau.addActionListener(e -> { currentPage = 1; hienThiTrangHienTai(null); });
        btnTrangTruoc.addActionListener(e -> { if (currentPage > 1) { currentPage--; hienThiTrangHienTai(null); } });
        btnTrangSau.addActionListener(e -> { if (currentPage < totalPages) { currentPage++; hienThiTrangHienTai(null); } });
        btnTrangCuoi.addActionListener(e -> { currentPage = totalPages; hienThiTrangHienTai(null); });

        btnMoKiemTraBaoGia.addActionListener(e -> {
            if (caDangChon != null) {
                Navigator.go(Screen.KIEM_TRA_XE_KTV, caDangChon.maPhieuSC());
            }
        });

        btnBatDauSua.addActionListener(e -> xuLyBatDauSua());
        btnChoLinhKien.addActionListener(e -> xuLyChoLinhKien());
        btnHoanThanhSua.addActionListener(e -> xuLyHoanThanh());
        btnLuuGhiChu.addActionListener(e -> xuLyLuuGhiChu());
        btnYeuCauPhuTung.addActionListener(e -> Navigator.go(Screen.YEU_CAU_PHU_TUNG,
                caDangChon != null ? caDangChon.maPhieuSC() : null));

        JPopupMenu menuGhiChu = new JPopupMenu();
        JMenuItem miCopy = new JMenuItem("Chèn nội dung từ kết luận chẩn đoán");
        miCopy.addActionListener(e -> {
            String kl = txtKetLuanChanDoan.getText().trim();
            if (!kl.isEmpty()) txtGhiChuThiCong.setText(kl);
        });
        JMenuItem miClear = new JMenuItem("Xóa trắng ghi chú thực hiện");
        miClear.addActionListener(e -> txtGhiChuThiCong.setText(""));
        menuGhiChu.add(miCopy);
        menuGhiChu.add(miClear);
        btnTuyChonGhiChu.addActionListener(e -> menuGhiChu.show(btnTuyChonGhiChu, 0, btnTuyChonGhiChu.getHeight() + 4));
    }

    private static JLabel mucTieuDe(String text) {
        JLabel l = UI.label(text, Font.BOLD, 12, Theme.NAVY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel nhanNho(String text) {
        JLabel l = UI.label(text, Font.BOLD, 11, Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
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

    private static JButton solidButton(String text, Color bg, Color hover) {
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

    private static String nullToDash(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}

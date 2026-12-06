package gui.dialog;

import bus.PhieuTiepNhanSuaChuaBus;
import bus.PhieuTiepNhanSuaChuaBus.CapNhatThongTinInput;
import com.formdev.flatlaf.FlatClientProperties;
import dao.DichVuDao;
import dao.NhanVienDao;
import dao.NhanVienDao.KtvWithLoad;
import dao.PhieuTiepNhanSuaChuaDao;
import dao.PhuTungDao;
import entity.ChiTietDichVu;
import entity.ChiTietLinhKien;
import entity.DichVu;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuTiepNhanSuaChua;
import entity.PhuTung;
import entity.Xe;
import gui.component.Msg;
import gui.component.Theme;
import gui.component.UI;
import util.Fmt;
import util.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Window;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại Chỉnh sửa thông tin phiếu tiếp nhận – sửa chữa (Modal Dialog).
 * Có bố cục đồng nhất với màn hình lập phiếu và cho phép thêm/bớt dịch vụ thi công.
 */
public final class SuaPhieuModalDialog extends JDialog {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private PhieuTiepNhanSuaChua phieu;
    private final Runnable onSavedCallback;
    private final PhieuTiepNhanSuaChuaBus phieuBus = new PhieuTiepNhanSuaChuaBus();
    private final PhieuTiepNhanSuaChuaDao phieuDao = new PhieuTiepNhanSuaChuaDao();

    // Khách hàng & Xe (Chỉ đọc)
    private final JLabel lblCustomerDisplay = new JLabel("---");
    private final JLabel lblCustomerContact = UI.muted("---");
    private final JLabel lblVehicleDisplay = new JLabel("---");
    private final JLabel lblVehicleSummary = UI.muted("---");

    // Thông tin tiếp nhận
    private final JTextField txtMaPhieu = new JTextField();
    private final JTextField txtThoiGianTiepNhan = new JTextField();
    private final JTextField txtNhanVienTiepNhan = new JTextField();
    private final JComboBox<String> cboTechnician = new JComboBox<>();
    private final JTextField txtOdo = new JTextField();
    private final JComboBox<String> cboFuel = new JComboBox<>(new String[]{
            "0% (Hết)", "25% (1/4 bình)", "50% (1/2 bình)", "75% (3/4 bình)", "100% (Đầy bình)"
    });
    private final JTextField txtHenTra = new JTextField();
    private final JTextArea taYeuCau = new JTextArea(3, 20);
    private final JTextArea taTinhTrang = new JTextArea(3, 20);
    private final JTextField txtGhiChu = new JTextField();

    // Dịch vụ thi công
    private final JComboBox<String> cboDichVu = new JComboBox<>();
    private final JComboBox<String> cboKtvDichVu = new JComboBox<>();
    private final JSpinner spnSoLuongDV = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JTextField txtGhiChuDV = new JTextField();
    private final JButton btnThemDV = UI.primaryButton("+ Thêm dịch vụ");
    private final JButton btnBoDV = UI.dangerButton("Bỏ chọn");
    private final JButton btnGanKtvDV = UI.secondaryButton("Phân công KTV cho DV chọn");
    private final DefaultTableModel modelDichVu = new DefaultTableModel(
            new String[]{"STT", "Mã DV", "Tên dịch vụ", "KTV phụ trách", "Trạng thái", "SL", "Đơn giá", "Thành tiền", "Ghi chú"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblDichVu = UI.table(modelDichVu);
    private final JLabel lblTongTienDichVu = UI.label("Tổng tiền dịch vụ tạm tính: 0 đ", Font.BOLD, 13, Theme.NAVY);

    // Linh kiện / Phụ tùng trên phiếu
    private final JComboBox<String> cboPhuTung = new JComboBox<>();
    private final JSpinner spnSoLuongLK = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JTextField txtGhiChuLK = new JTextField();
    private final JButton btnThemLK = UI.primaryButton("+ Thêm phụ tùng");
    private final JButton btnBoLK = UI.dangerButton("Bỏ chọn");
    private final DefaultTableModel modelLinhKien = new DefaultTableModel(
            new String[]{"STT", "Mã PT", "Tên phụ tùng", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền", "Ghi chú"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblLinhKien = UI.table(modelLinhKien);
    private final JLabel lblTongTienLinhKien = UI.label("Tổng tiền phụ tùng: 0 đ", Font.BOLD, 13, Theme.NAVY);
    private final JLabel lblTongChiPhi = UI.label("Tổng chi phí tạm tính (DV + PT): 0 đ", Font.BOLD, 14, Theme.INFO);

    // Footer actions
    private final JLabel lblStatusMsg = UI.muted("Đang chỉnh sửa phiếu tiếp nhận. Nhấn 'Lưu thay đổi' để hoàn tất.");
    private final JButton btnCancel = UI.secondaryButton("Hủy bỏ");
    private final JButton btnSave = UI.primaryButton("Lưu thay đổi");

    private final List<KtvWithLoad> listKtv = new ArrayList<>();
    private final List<DichVu> listAvailableServices = new ArrayList<>();
    private final List<PhuTung> listAvailableParts = new ArrayList<>();
    private boolean thanhCong = false;

    public SuaPhieuModalDialog(Window owner, PhieuTiepNhanSuaChua phieu, Runnable onSavedCallback) {
        super(owner, "Chỉnh sửa thông tin phiếu – " + phieu.getMaPhieu(), ModalityType.APPLICATION_MODAL);
        this.phieu = phieu;
        this.onSavedCallback = onSavedCallback;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle maxBounds = ge.getMaximumWindowBounds();
        int dialogW = Math.min(1100, maxBounds.width - 40);
        int dialogH = Math.min(620, maxBounds.height - 40);
        setPreferredSize(new Dimension(dialogW, dialogH));
        setLayout(new BorderLayout());

        buildUI();
        loadTechnicians();
        loadAvailableServices();
        loadAvailableParts();
        fillData();
        initEvents();

        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isThanhCong() {
        return thanhCong;
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        // Header
        JPanel pHead = new JPanel(new BorderLayout());
        pHead.setOpaque(false);
        pHead.add(UI.h1("Chỉnh sửa phiếu tiếp nhận – sửa chữa"), BorderLayout.NORTH);
        pHead.add(UI.muted("Cập nhật kỹ thuật viên phụ trách, số km, nhiên liệu, yêu cầu, dịch vụ và phụ tùng."), BorderLayout.SOUTH);
        root.add(pHead, BorderLayout.NORTH);

        // Body with ScrollPane
        JPanel pBody = new JPanel();
        pBody.setOpaque(false);
        pBody.setLayout(new BoxLayout(pBody, BoxLayout.Y_AXIS));

        pBody.add(buildCardCustomerVehicle());
        pBody.add(Box.createVerticalStrut(10));
        pBody.add(buildCardReceptionInfo());
        pBody.add(Box.createVerticalStrut(10));
        pBody.add(buildCardServices());
        pBody.add(Box.createVerticalStrut(10));
        pBody.add(buildCardParts());

        JScrollPane scroll = new JScrollPane(pBody);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel pFoot = new JPanel(new BorderLayout(12, 0));
        pFoot.setOpaque(false);
        pFoot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));

        pFoot.add(lblStatusMsg, BorderLayout.WEST);

        JPanel pFootBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pFootBtns.setOpaque(false);
        btnCancel.setPreferredSize(new Dimension(100, 36));
        btnSave.setPreferredSize(new Dimension(160, 36));
        pFootBtns.add(btnCancel);
        pFootBtns.add(btnSave);
        pFoot.add(pFootBtns, BorderLayout.EAST);

        root.add(pFoot, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
    }

    private JPanel buildCardCustomerVehicle() {
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(LEFT_ALIGNMENT);

        card.add(UI.h2("Khách hàng & Phương tiện"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        // Cột Khách hàng (Chỉ đọc)
        JPanel pCustCol = new JPanel(new BorderLayout(0, 4));
        pCustCol.setOpaque(false);

        RoundedPanel pCustBox = new RoundedPanel(10, new Color(0xF1, 0xF5, 0xF9));
        pCustBox.borderColor(Theme.BORDER);
        pCustBox.setLayout(new BorderLayout(8, 0));
        pCustBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pCustBox.setPreferredSize(new Dimension(0, 38));
        lblCustomerDisplay.setFont(Theme.font(Font.BOLD, 13));
        lblCustomerDisplay.setForeground(Theme.TEXT);
        pCustBox.add(lblCustomerDisplay, BorderLayout.CENTER);

        pCustCol.add(pCustBox, BorderLayout.NORTH);
        pCustCol.add(lblCustomerContact, BorderLayout.SOUTH);
        grid.add(wrapField("Khách hàng tiếp nhận (chỉ đọc)", pCustCol));

        // Cột Xe (Chỉ đọc)
        JPanel pVehCol = new JPanel(new BorderLayout(0, 4));
        pVehCol.setOpaque(false);

        RoundedPanel pVehBox = new RoundedPanel(10, new Color(0xF1, 0xF5, 0xF9));
        pVehBox.borderColor(Theme.BORDER);
        pVehBox.setLayout(new BorderLayout(8, 0));
        pVehBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pVehBox.setPreferredSize(new Dimension(0, 38));
        lblVehicleDisplay.setFont(Theme.font(Font.BOLD, 13));
        lblVehicleDisplay.setForeground(Theme.TEXT);
        pVehBox.add(lblVehicleDisplay, BorderLayout.CENTER);

        pVehCol.add(pVehBox, BorderLayout.NORTH);
        pVehCol.add(lblVehicleSummary, BorderLayout.SOUTH);
        grid.add(wrapField("Phương tiện (chỉ đọc)", pVehCol));

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCardReceptionInfo() {
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(LEFT_ALIGNMENT);

        card.add(UI.h2("Thông tin tiếp nhận – sửa chữa"), BorderLayout.NORTH);

        JPanel pContent = new JPanel();
        pContent.setOpaque(false);
        pContent.setLayout(new BoxLayout(pContent, BoxLayout.Y_AXIS));

        // Hàng 1: Mã phiếu | Thời gian tiếp nhận | Người tiếp nhận
        JPanel row1 = new JPanel(new GridLayout(1, 3, 14, 0));
        row1.setOpaque(false);

        txtMaPhieu.setEditable(false);
        txtMaPhieu.setBackground(new Color(0xF1, 0xF5, 0xF9));
        txtMaPhieu.setFont(Theme.font(Font.PLAIN, 13));
        txtMaPhieu.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#E2E8F0");
        txtMaPhieu.setPreferredSize(new Dimension(0, 36));
        row1.add(wrapField("Mã phiếu (chỉ đọc)", txtMaPhieu));

        txtThoiGianTiepNhan.setEditable(false);
        txtThoiGianTiepNhan.setBackground(new Color(0xF1, 0xF5, 0xF9));
        txtThoiGianTiepNhan.setFont(Theme.font(Font.PLAIN, 13));
        txtThoiGianTiepNhan.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#E2E8F0");
        txtThoiGianTiepNhan.setPreferredSize(new Dimension(0, 36));
        row1.add(wrapField("Thời gian tiếp nhận ban đầu", txtThoiGianTiepNhan));

        txtNhanVienTiepNhan.setEditable(false);
        txtNhanVienTiepNhan.setBackground(new Color(0xF1, 0xF5, 0xF9));
        txtNhanVienTiepNhan.setFont(Theme.font(Font.PLAIN, 13));
        txtNhanVienTiepNhan.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#E2E8F0");
        txtNhanVienTiepNhan.setPreferredSize(new Dimension(0, 36));
        row1.add(wrapField("Người tiếp nhận", txtNhanVienTiepNhan));
        pContent.add(row1);
        pContent.add(Box.createVerticalStrut(10));

        // Hàng 2: ODO | Mức nhiên liệu (bỏ KTV chính và Dự kiến hẹn trả xe)
        JPanel row2 = new JPanel(new GridLayout(1, 2, 14, 0));
        row2.setOpaque(false);

        txtOdo.setFont(Theme.font(Font.PLAIN, 13));
        txtOdo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập số km");
        txtOdo.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        txtOdo.setPreferredSize(new Dimension(0, 36));
        row2.add(wrapField("Số km tiếp nhận (ODO) *", txtOdo));

        cboFuel.setFont(Theme.font(Font.PLAIN, 13));
        cboFuel.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");
        cboFuel.setPreferredSize(new Dimension(0, 36));
        row2.add(wrapField("Mức nhiên liệu hiện tại *", cboFuel));
        pContent.add(row2);
        pContent.add(Box.createVerticalStrut(10));

        // Hàng 3: Yêu cầu của khách hàng (toàn chiều rộng)
        taYeuCau.setFont(Theme.font(Font.PLAIN, 13));
        taYeuCau.setLineWrap(true);
        taYeuCau.setWrapStyleWord(true);
        taYeuCau.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:6,8,6,8; borderColor:#D5DBE5");
        JScrollPane spYc = new JScrollPane(taYeuCau);
        spYc.setPreferredSize(new Dimension(0, 48));
        spYc.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        pContent.add(wrapField("Yêu cầu của khách hàng *", spYc));
        pContent.add(Box.createVerticalStrut(8));

        // Hàng 4: Tình trạng xe khi tiếp nhận (đặt xuống dưới dòng yêu cầu của khách)
        taTinhTrang.setFont(Theme.font(Font.PLAIN, 13));
        taTinhTrang.setLineWrap(true);
        taTinhTrang.setWrapStyleWord(true);
        taTinhTrang.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        JScrollPane spTt = new JScrollPane(taTinhTrang);
        spTt.setPreferredSize(new Dimension(0, 48));
        spTt.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        pContent.add(wrapField("Tình trạng xe khi tiếp nhận (vết xước, đèn báo lỗi, móp méo...)", spTt));
        pContent.add(Box.createVerticalStrut(8));

        // Hàng 5: Ghi chú kỹ thuật bổ sung
        txtGhiChu.setFont(Theme.font(Font.PLAIN, 13));
        txtGhiChu.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ghi chú kỹ thuật / điều phối bổ sung...");
        txtGhiChu.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        txtGhiChu.setPreferredSize(new Dimension(0, 36));
        pContent.add(wrapField("Ghi chú kỹ thuật / điều phối bổ sung", txtGhiChu));

        card.add(pContent, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCardServices() {
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JPanel pHead = new JPanel(new BorderLayout(0, 8));
        pHead.setOpaque(false);
        pHead.add(UI.h2("Dịch vụ thi công (Phân công KTV cho từng dịch vụ)"), BorderLayout.NORTH);

        JPanel pControls = new JPanel();
        pControls.setOpaque(false);
        pControls.setLayout(new BoxLayout(pControls, BoxLayout.Y_AXIS));

        JPanel pRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pRow1.setOpaque(false);

        cboDichVu.setFont(Theme.font(Font.PLAIN, 13));
        cboDichVu.setPreferredSize(new Dimension(320, 36));
        cboDichVu.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");

        spnSoLuongDV.setFont(Theme.font(Font.PLAIN, 13));
        spnSoLuongDV.setPreferredSize(new Dimension(65, 36));
        spnSoLuongDV.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");

        txtGhiChuDV.setFont(Theme.font(Font.PLAIN, 13));
        txtGhiChuDV.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ghi chú dịch vụ...");
        txtGhiChuDV.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        txtGhiChuDV.setPreferredSize(new Dimension(200, 36));

        btnThemDV.setPreferredSize(new Dimension(135, 36));
        btnBoDV.setPreferredSize(new Dimension(100, 36));

        pRow1.add(UI.label("Dịch vụ:", Font.BOLD, 12, Theme.TEXT));
        pRow1.add(cboDichVu);
        pRow1.add(UI.label("SL:", Font.BOLD, 12, Theme.TEXT));
        pRow1.add(spnSoLuongDV);
        pRow1.add(txtGhiChuDV);
        pRow1.add(btnThemDV);
        pRow1.add(btnBoDV);

        JPanel pRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pRow2.setOpaque(false);
        cboKtvDichVu.setFont(Theme.font(Font.PLAIN, 13));
        cboKtvDichVu.setPreferredSize(new Dimension(520, 34));
        cboKtvDichVu.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");
        btnGanKtvDV.setPreferredSize(new Dimension(215, 34));
        pRow2.add(UI.label("KTV làm dịch vụ:", Font.BOLD, 12, Theme.MUTED));
        pRow2.add(cboKtvDichVu);
        pRow2.add(btnGanKtvDV);

        pControls.add(pRow1);
        pControls.add(Box.createVerticalStrut(6));
        pControls.add(pRow2);
        pHead.add(pControls, BorderLayout.CENTER);
        card.add(pHead, BorderLayout.NORTH);

        // Table
        tblDichVu.setRowHeight(30);
        tblDichVu.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblDichVu.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblDichVu.getColumnModel().getColumn(2).setPreferredWidth(210);
        tblDichVu.getColumnModel().getColumn(3).setPreferredWidth(145);
        tblDichVu.getColumnModel().getColumn(4).setPreferredWidth(105);
        tblDichVu.getColumnModel().getColumn(5).setPreferredWidth(45);
        tblDichVu.getColumnModel().getColumn(6).setPreferredWidth(90);
        tblDichVu.getColumnModel().getColumn(7).setPreferredWidth(100);
        tblDichVu.getColumnModel().getColumn(8).setPreferredWidth(135);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblDichVu.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        tblDichVu.getColumnModel().getColumn(4).setCellRenderer(centerRender);
        tblDichVu.getColumnModel().getColumn(5).setCellRenderer(centerRender);

        DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
        rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDichVu.getColumnModel().getColumn(6).setCellRenderer(rightRender);
        tblDichVu.getColumnModel().getColumn(7).setCellRenderer(rightRender);

        JScrollPane sp = new JScrollPane(tblDichVu);
        sp.setPreferredSize(new Dimension(0, 130));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        card.add(sp, BorderLayout.CENTER);

        JPanel pBot = new JPanel(new BorderLayout());
        pBot.setOpaque(false);
        pBot.add(lblTongTienDichVu, BorderLayout.EAST);
        card.add(pBot, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildCardParts() {
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JPanel pHead = new JPanel(new BorderLayout(0, 8));
        pHead.setOpaque(false);
        pHead.add(UI.h2("Phụ tùng / Linh kiện trên phiếu"), BorderLayout.NORTH);

        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pTop.setOpaque(false);

        cboPhuTung.setFont(Theme.font(Font.PLAIN, 13));
        cboPhuTung.setPreferredSize(new Dimension(320, 36));
        cboPhuTung.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");

        spnSoLuongLK.setFont(Theme.font(Font.PLAIN, 13));
        spnSoLuongLK.setPreferredSize(new Dimension(65, 36));
        spnSoLuongLK.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");

        txtGhiChuLK.setFont(Theme.font(Font.PLAIN, 13));
        txtGhiChuLK.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ghi chú phụ tùng...");
        txtGhiChuLK.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        txtGhiChuLK.setPreferredSize(new Dimension(200, 36));

        btnThemLK.setPreferredSize(new Dimension(145, 36));
        btnBoLK.setPreferredSize(new Dimension(100, 36));

        pTop.add(UI.label("Phụ tùng:", Font.BOLD, 12, Theme.TEXT));
        pTop.add(cboPhuTung);
        pTop.add(UI.label("SL:", Font.BOLD, 12, Theme.TEXT));
        pTop.add(spnSoLuongLK);
        pTop.add(txtGhiChuLK);
        pTop.add(btnThemLK);
        pTop.add(btnBoLK);

        pHead.add(pTop, BorderLayout.CENTER);
        card.add(pHead, BorderLayout.NORTH);

        tblLinhKien.setRowHeight(30);
        tblLinhKien.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblLinhKien.getColumnModel().getColumn(1).setPreferredWidth(85);
        tblLinhKien.getColumnModel().getColumn(2).setPreferredWidth(250);
        tblLinhKien.getColumnModel().getColumn(3).setPreferredWidth(65);
        tblLinhKien.getColumnModel().getColumn(4).setPreferredWidth(65);
        tblLinhKien.getColumnModel().getColumn(5).setPreferredWidth(100);
        tblLinhKien.getColumnModel().getColumn(6).setPreferredWidth(110);
        tblLinhKien.getColumnModel().getColumn(7).setPreferredWidth(150);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblLinhKien.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        tblLinhKien.getColumnModel().getColumn(3).setCellRenderer(centerRender);
        tblLinhKien.getColumnModel().getColumn(4).setCellRenderer(centerRender);

        DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
        rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
        tblLinhKien.getColumnModel().getColumn(5).setCellRenderer(rightRender);
        tblLinhKien.getColumnModel().getColumn(6).setCellRenderer(rightRender);

        JScrollPane sp = new JScrollPane(tblLinhKien);
        sp.setPreferredSize(new Dimension(0, 120));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        card.add(sp, BorderLayout.CENTER);

        JPanel pBot = new JPanel(new BorderLayout());
        pBot.setOpaque(false);
        pBot.add(lblTongTienLinhKien, BorderLayout.WEST);
        pBot.add(lblTongChiPhi, BorderLayout.EAST);
        card.add(pBot, BorderLayout.SOUTH);

        return card;
    }

    private JPanel wrapField(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = UI.label(label, Font.BOLD, 12, Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void loadTechnicians() {
        cboTechnician.removeAllItems();
        cboTechnician.addItem("-- Chưa phân công --");
        cboKtvDichVu.removeAllItems();
        cboKtvDichVu.addItem("-- Mặc định theo KTV chính --");
        try {
            listKtv.clear();
            listKtv.addAll(new NhanVienDao().findKyThuatVienKemTai());
            for (KtvWithLoad item : listKtv) {
                String txt = item.formatComboText();
                cboTechnician.addItem(txt);
                cboKtvDichVu.addItem(txt);
            }
            DefaultListCellRenderer ktvRenderer = new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (!isSelected && value != null) {
                        String text = value.toString();
                        if (text.contains("Rảnh - 0 xe")) {
                            lbl.setForeground(Theme.SUCCESS);
                        } else if (text.contains("Đang xử lý")) {
                            lbl.setForeground(Theme.TEXT);
                        }
                    }
                    return lbl;
                }
            };
            cboTechnician.setRenderer(ktvRenderer);
            cboKtvDichVu.setRenderer(ktvRenderer);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadAvailableServices() {
        cboDichVu.removeAllItems();
        cboDichVu.addItem("-- Chọn dịch vụ thêm vào --");
        try {
            listAvailableServices.clear();
            listAvailableServices.addAll(new DichVuDao().findActive());
            for (DichVu dv : listAvailableServices) {
                cboDichVu.addItem(dv.getMaDichVu() + " - " + dv.getTenDichVu() + " (" + Fmt.money(dv.getTienCong()) + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadAvailableParts() {
        cboPhuTung.removeAllItems();
        cboPhuTung.addItem("-- Chọn phụ tùng thêm vào --");
        try {
            listAvailableParts.clear();
            listAvailableParts.addAll(new PhuTungDao().findAll());
            for (PhuTung pt : listAvailableParts) {
                cboPhuTung.addItem(pt.getMaPhuTung() + " - " + pt.getTenPhuTung()
                        + " (" + Fmt.money(pt.getDonGiaBan()) + " · Tồn: " + pt.getSoLuongTon() + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void fillData() {
        txtMaPhieu.setText(phieu.getMaPhieu());

        Xe xe = phieu.getXe();
        KhachHang kh = xe != null ? xe.getKhachHang() : null;

        if (kh != null) {
            lblCustomerDisplay.setText(kh.getHoTen());
            lblCustomerContact.setText("Mã KH: " + kh.getMaKH() + " · SĐT: " + kh.getSoDienThoai());
        } else {
            lblCustomerDisplay.setText("---");
            lblCustomerContact.setText("---");
        }

        if (xe != null) {
            lblVehicleDisplay.setText(xe.getBienSo());
            lblVehicleSummary.setText(String.format("Hãng: %s · Model: %s · ODO hiện tại: %,.0f km",
                    xe.getHangXe() != null ? xe.getHangXe() : "---",
                    xe.getModel() != null ? xe.getModel() : "---",
                    xe.getSoKmHienTai()));
        } else {
            lblVehicleDisplay.setText("---");
            lblVehicleSummary.setText("---");
        }

        txtThoiGianTiepNhan.setText(phieu.getNgayGioTiepNhan() != null
                ? phieu.getNgayGioTiepNhan().format(DT_FMT) : "---");

        txtNhanVienTiepNhan.setText(phieu.getNhanVienTiepNhan() != null
                ? String.format("%s (%s)", phieu.getNhanVienTiepNhan().getHoTen(), phieu.getNhanVienTiepNhan().getMaNV())
                : "---");

        if (phieu.getNhanVienKyThuat() != null) {
            String ma = phieu.getNhanVienKyThuat().getMaNV();
            for (int i = 0; i < listKtv.size(); i++) {
                if (listKtv.get(i).nhanVien().getMaNV().equalsIgnoreCase(ma)) {
                    cboTechnician.setSelectedIndex(i + 1);
                    break;
                }
            }
        }

        txtOdo.setText(String.format(java.util.Locale.ROOT, "%.0f", phieu.getSoKmTiepNhan()));

        float f = phieu.getMucNhienLieu();
        if (f <= 0.05f) cboFuel.setSelectedIndex(0);
        else if (f <= 0.35f) cboFuel.setSelectedIndex(1);
        else if (f <= 0.65f) cboFuel.setSelectedIndex(2);
        else if (f <= 0.85f) cboFuel.setSelectedIndex(3);
        else cboFuel.setSelectedIndex(4);

        if (phieu.getThoiGianHenTra() != null) {
            txtHenTra.setText(phieu.getThoiGianHenTra().format(DT_FMT));
        }

        taYeuCau.setText(phieu.getYeuCauBanDau() != null ? phieu.getYeuCauBanDau() : "");
        taTinhTrang.setText(phieu.getTinhTrangXe() != null ? phieu.getTinhTrangXe() : "");
        txtGhiChu.setText(phieu.getGhiChuKyThuat() != null ? phieu.getGhiChuKyThuat() : "");

        reloadServicesTable();
    }

    private void reloadServicesTable() {
        try {
            phieu = phieuDao.findById(phieu.getMaPhieu());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        modelDichVu.setRowCount(0);
        double tongDv = 0;
        int sttDv = 1;
        List<ChiTietDichVu> dsDv = phieu != null ? phieu.getChiTietDichVu() : null;
        if (dsDv != null) {
            for (ChiTietDichVu ct : dsDv) {
                DichVu dv = ct.getDichVu();
                double thanhTien = ct.getThanhTien();
                tongDv += thanhTien;
                String tenKtv = ct.getNhanVienKyThuat() != null && ct.getNhanVienKyThuat().getHoTen() != null
                        ? ct.getNhanVienKyThuat().getHoTen()
                        : (phieu.getNhanVienKyThuat() != null && phieu.getNhanVienKyThuat().getHoTen() != null
                        ? phieu.getNhanVienKyThuat().getHoTen() : "Chưa phân công");
                modelDichVu.addRow(new Object[]{
                        sttDv++,
                        dv != null ? dv.getMaDichVu() : "",
                        dv != null ? dv.getTenDichVu() : "",
                        tenKtv,
                        ct.getTrangThaiHienThi(),
                        ct.getSoLuong(),
                        Fmt.money(ct.getDonGiaThucHien()),
                        Fmt.money(thanhTien),
                        ct.getGhiChu() != null ? ct.getGhiChu() : ""
                });
            }
        }
        lblTongTienDichVu.setText("Tổng tiền dịch vụ tạm tính: " + Fmt.money(tongDv));

        modelLinhKien.setRowCount(0);
        double tongLk = 0;
        int sttLk = 1;
        List<ChiTietLinhKien> dsLk = phieu != null ? phieu.getChiTietLinhKien() : null;
        if (dsLk != null) {
            for (ChiTietLinhKien ct : dsLk) {
                PhuTung pt = ct.getPhuTung();
                double thanhTien = ct.getThanhTien();
                tongLk += thanhTien;
                modelLinhKien.addRow(new Object[]{
                        sttLk++,
                        pt != null ? pt.getMaPhuTung() : "",
                        pt != null ? pt.getTenPhuTung() : "",
                        pt != null && pt.getDonViTinh() != null ? pt.getDonViTinh() : "",
                        ct.getSoLuong(),
                        Fmt.money(ct.getDonGiaXuat()),
                        Fmt.money(thanhTien),
                        ct.getGhiChu() != null ? ct.getGhiChu() : ""
                });
            }
        }
        lblTongTienLinhKien.setText("Tổng tiền phụ tùng: " + Fmt.money(tongLk));
        lblTongChiPhi.setText("Tổng chi phí tạm tính (DV + PT): " + Fmt.money(tongDv + tongLk));
    }

    private void handleAddService() {
        int idx = cboDichVu.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= listAvailableServices.size()) {
            Msg.error(this, "Vui lòng chọn dịch vụ từ danh mục.");
            return;
        }

        DichVu dv = listAvailableServices.get(idx - 1);
        int sl = (int) spnSoLuongDV.getValue();
        String note = txtGhiChuDV.getText().trim();
        String maKtvDv = null;
        int ktvDvIdx = cboKtvDichVu.getSelectedIndex();
        if (ktvDvIdx > 0 && ktvDvIdx - 1 < listKtv.size()) {
            maKtvDv = listKtv.get(ktvDvIdx - 1).nhanVien().getMaNV();
        }

        try {
            phieuBus.themDichVu(phieu.getMaPhieu(), dv.getMaDichVu(), sl, note.isEmpty() ? null : note, maKtvDv);
            Msg.info(this, "Đã thêm dịch vụ '" + dv.getTenDichVu() + "' vào phiếu.");
            cboDichVu.setSelectedIndex(0);
            cboKtvDichVu.setSelectedIndex(0);
            txtGhiChuDV.setText("");
            spnSoLuongDV.setValue(1);
            loadTechnicians();
            reloadServicesTable();
            if (onSavedCallback != null) onSavedCallback.run();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void handleAssignServiceKtv() {
        int row = tblDichVu.getSelectedRow();
        if (row < 0 || phieu == null || phieu.getChiTietDichVu() == null || row >= phieu.getChiTietDichVu().size()) {
            Msg.error(this, "Vui lòng chọn 1 dòng dịch vụ trên bảng để phân công KTV.");
            return;
        }
        int ktvIdx = cboKtvDichVu.getSelectedIndex();
        if (ktvIdx <= 0 || ktvIdx - 1 >= listKtv.size()) {
            Msg.error(this, "Vui lòng chọn Kỹ thuật viên ở ô 'KTV làm dịch vụ'.");
            return;
        }
        ChiTietDichVu ct = phieu.getChiTietDichVu().get(row);
        NhanVien ktv = listKtv.get(ktvIdx - 1).nhanVien();
        try {
            phieuBus.phanCongKtvChoDichVu(phieu.getMaPhieu(), ct.getDichVu().getMaDichVu(), ktv.getMaNV());
            Msg.info(this, "Đã phân công KTV " + ktv.getHoTen() + " phụ trách dịch vụ '" + ct.getDichVu().getTenDichVu() + "'.");
            loadTechnicians();
            reloadServicesTable();
            if (onSavedCallback != null) onSavedCallback.run();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void handleRemoveService() {
        int row = tblDichVu.getSelectedRow();
        if (row < 0 || phieu == null || phieu.getChiTietDichVu() == null || row >= phieu.getChiTietDichVu().size()) {
            Msg.error(this, "Vui lòng chọn dòng dịch vụ cần bỏ.");
            return;
        }

        ChiTietDichVu ct = phieu.getChiTietDichVu().get(row);
        if (!Msg.confirm(this, "Bạn có chắc chắn muốn bỏ dịch vụ '" + ct.getDichVu().getTenDichVu() + "'?")) {
            return;
        }

        try {
            phieuBus.xoaDichVu(phieu.getMaPhieu(), ct.getDichVu().getMaDichVu());
            Msg.info(this, "Đã bỏ dịch vụ khỏi phiếu.");
            reloadServicesTable();
            if (onSavedCallback != null) onSavedCallback.run();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void handleAddPart() {
        int idx = cboPhuTung.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= listAvailableParts.size()) {
            Msg.error(this, "Vui lòng chọn phụ tùng từ danh mục.");
            return;
        }

        PhuTung pt = listAvailableParts.get(idx - 1);
        int sl = (int) spnSoLuongLK.getValue();
        String note = txtGhiChuLK.getText().trim();

        if (sl > pt.getSoLuongTon()) {
            Msg.error(this, "Số lượng yêu cầu (" + sl + ") vượt tồn kho hiện tại (" + pt.getSoLuongTon() + ").");
            return;
        }

        try {
            phieuBus.themLinhKien(phieu.getMaPhieu(), pt.getMaPhuTung(), sl, note.isEmpty() ? null : note);
            Msg.info(this, "Đã thêm phụ tùng '" + pt.getTenPhuTung() + "' vào phiếu.");
            loadAvailableParts();
            cboPhuTung.setSelectedIndex(0);
            txtGhiChuLK.setText("");
            spnSoLuongLK.setValue(1);
            reloadServicesTable();
            if (onSavedCallback != null) onSavedCallback.run();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void handleRemovePart() {
        int row = tblLinhKien.getSelectedRow();
        if (row < 0 || phieu == null || phieu.getChiTietLinhKien() == null || row >= phieu.getChiTietLinhKien().size()) {
            Msg.error(this, "Vui lòng chọn dòng phụ tùng cần bỏ.");
            return;
        }

        ChiTietLinhKien ct = phieu.getChiTietLinhKien().get(row);
        String tenPt = ct.getPhuTung() != null ? ct.getPhuTung().getTenPhuTung() : "";
        String maPt = ct.getPhuTung() != null ? ct.getPhuTung().getMaPhuTung() : "";
        if (!Msg.confirm(this, "Bỏ phụ tùng '" + tenPt + "' khỏi phiếu? Số lượng tồn kho sẽ được hoàn lại.")) {
            return;
        }

        try {
            phieuBus.xoaLinhKien(phieu.getMaPhieu(), maPt);
            Msg.info(this, "Đã bỏ phụ tùng khỏi phiếu.");
            loadAvailableParts();
            reloadServicesTable();
            if (onSavedCallback != null) onSavedCallback.run();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
        }
    }

    private void handleSave() {
        String odoStr = txtOdo.getText().trim();
        if (odoStr.isEmpty()) {
            Msg.error(this, "Vui lòng nhập số km tiếp nhận (ODO).");
            return;
        }
        float odo;
        try {
            String normalizedOdo = odoStr.replace(",", "");
            if (normalizedOdo.matches("\\d{1,3}(\\.\\d{3})+")) {
                normalizedOdo = normalizedOdo.replace(".", "");
            }
            odo = Float.parseFloat(normalizedOdo);
            if (odo < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            Msg.error(this, "Số km tiếp nhận phải là số dương hợp lệ.");
            return;
        }

        String yc = taYeuCau.getText().trim();
        if (yc.isEmpty()) {
            Msg.error(this, "Vui lòng nhập yêu cầu của khách hàng.");
            return;
        }

        String tt = taTinhTrang.getText().trim();
        String gc = txtGhiChu.getText().trim();

        float fuel = switch (cboFuel.getSelectedIndex()) {
            case 0 -> 0.0f;
            case 1 -> 0.25f;
            case 2 -> 0.5f;
            case 3 -> 0.75f;
            case 4 -> 1.0f;
            default -> 0.5f;
        };

        String maKtv = phieu.getNhanVienKyThuat() != null ? phieu.getNhanVienKyThuat().getMaNV() : null;
        LocalDateTime henTra = phieu.getThoiGianHenTra();

        CapNhatThongTinInput input = new CapNhatThongTinInput(
                phieu.getMaPhieu(),
                maKtv,
                odo,
                fuel,
                yc,
                tt,
                henTra,
                gc.isEmpty() ? null : gc
        );

        try {
            phieuBus.capNhatThongTinPhieu(input);
            Msg.info(this, "Đã cập nhật thông tin phiếu tiếp nhận thành công.");
            thanhCong = true;
            if (onSavedCallback != null) onSavedCallback.run();
            dispose();
        } catch (Exception ex) {
            Msg.error(this, "Lỗi cập nhật: " + ex.getMessage());
        }
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSave());
        btnThemDV.addActionListener(e -> handleAddService());
        btnBoDV.addActionListener(e -> handleRemoveService());
        btnGanKtvDV.addActionListener(e -> handleAssignServiceKtv());
        btnThemLK.addActionListener(e -> handleAddPart());
        btnBoLK.addActionListener(e -> handleRemovePart());
    }
}

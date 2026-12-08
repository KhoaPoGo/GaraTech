package gui.panel;

import bus.PhieuTiepNhanSuaChuaBus;
import com.formdev.flatlaf.FlatClientProperties;
import dao.PhieuTiepNhanSuaChuaDao.PhieuTiepNhanSuaChuaRow;
import entity.KhachHang;
import entity.PhieuTiepNhanSuaChua;
import entity.Xe;
import enums.TrangThaiPhieu;
import gui.Navigator;
import gui.component.BasePanel;
import gui.component.Msg;
import gui.component.Theme;
import gui.component.UI;
import gui.dialog.ChiTietPhieuModalDialog;
import gui.dialog.LapPhieuModalDialog;
import gui.dialog.SuaPhieuModalDialog;
import gui.dialog.ThanhToanHoaDonModalDialog;
import gui.dialog.TraCuuKhachHangDialog;
import util.RoundedPanel;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình Quản lý phiếu tiếp nhận – sửa chữa.
 * Hiển thị trực tiếp danh sách các phiếu với bộ lọc và tìm kiếm.
 * Các thao tác tạo mới, xem chi tiết và chỉnh sửa phiếu đều mở dạng Modal Dialog.
 */
public final class TiepNhanXePanel extends BasePanel {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PhieuTiepNhanSuaChuaBus phieuBus = new PhieuTiepNhanSuaChuaBus();

    // Dữ liệu bảng & phân trang (tối đa 10 phiếu / trang)
    private static final int PAGE_SIZE = 10;
    private int currentPage = 1;
    private List<PhieuTiepNhanSuaChuaRow> dsPhieu = new ArrayList<>();
    private final DefaultTableModel modelPhieu;
    private final JTable tblPhieu;

    // Components thanh công cụ
    private final JTextField txtTimKiem = new JTextField();
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(new String[]{
            "-- Lọc theo trạng thái --",
            "Tất cả trạng thái",
            "Đang kiểm tra (DANG_KIEM_TRA)",
            "Chờ xác nhận báo giá (CHO_BAO_GIA)",
            "Chờ sửa chữa (CHO_SUA)",
            "Đang sửa chữa (DANG_SUA)",
            "Chờ linh kiện (CHO_LINH_KIEN)",
            "Hoàn tất (HOAN_TAT)",
            "Đã thanh toán (DA_THANH_TOAN)",
            "Đã hủy (DA_HUY)"
    });
    private final JButton btnTim = UI.primaryButton("Tìm kiếm");
    private final JButton btnLamMoi = UI.secondaryButton("Làm mới");

    // Nút phân trang
    private final JLabel lblPaging = UI.muted("Trang 1 / 1");
    private final JButton btnTrangTruoc = UI.secondaryButton("< Trước");
    private final JButton btnTrangSau = UI.secondaryButton("Sau >");

    // Action buttons
    private final JButton btnXemChiTiet = UI.secondaryButton("Xem chi tiết");
    private final JButton btnSuaPhieu = UI.secondaryButton("Sửa / Phân công");
    private final JButton btnThemPhieu = UI.primaryButton("+ Tạo phiếu tiếp nhận");

    private final JLabel lblSoLuong = UI.muted("Đang tải dữ liệu...");

    public TiepNhanXePanel() {
        super("", "Quản lý phiếu tiếp nhận – sửa chữa",
                "");

        // Nút hành động trên tiêu đề
        btnXemChiTiet.setEnabled(false);
        btnSuaPhieu.setEnabled(false);
        actions.add(btnXemChiTiet);
        actions.add(btnSuaPhieu);
        actions.add(btnThemPhieu);

        // Khởi tạo bảng danh sách phiếu
        String[] cols = {
                "STT", "Mã phiếu", "Thời gian tiếp nhận", "Biển số xe",
                "Hãng & Dòng xe", "Khách hàng", "Số điện thoại", "Trạng thái"
        };
        modelPhieu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPhieu = UI.table(modelPhieu);

        buildContent();
        initShortcuts();
        initEvents();

        lblSoLuong.setText("Nhập từ khóa hoặc chọn trạng thái để tra cứu phiếu tiếp nhận.");
    }

    private void buildContent() {
        JPanel pMain = new JPanel(new BorderLayout(0, 12));
        pMain.setOpaque(false);

        // 1. Thanh tìm kiếm & bộ lọc
        RoundedPanel cardFilter = new RoundedPanel(14, Theme.CARD);
        cardFilter.setLayout(new BorderLayout(12, 0));
        cardFilter.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel pLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pLeft.setOpaque(false);

        txtTimKiem.setFont(Theme.font(Font.PLAIN, 13));
        txtTimKiem.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm mã phiếu, biển số xe, khách hàng, SĐT...");
        txtTimKiem.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:4,8,4,8; borderColor:#D5DBE5");
        txtTimKiem.setPreferredSize(new Dimension(320, 36));
        pLeft.add(txtTimKiem);

        cboLocTrangThai.setFont(Theme.font(Font.PLAIN, 13));
        cboLocTrangThai.setPreferredSize(new Dimension(210, 36));
        cboLocTrangThai.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");
        pLeft.add(cboLocTrangThai);

        btnTim.setPreferredSize(new Dimension(115, 36));
        btnLamMoi.setPreferredSize(new Dimension(115, 36));
        pLeft.add(btnTim);
        pLeft.add(btnLamMoi);
        cardFilter.add(pLeft, BorderLayout.CENTER);

        pMain.add(cardFilter, BorderLayout.NORTH);

        // 2. Bảng dữ liệu
        RoundedPanel cardTable = new RoundedPanel(14, Theme.CARD);
        cardTable.setLayout(new BorderLayout(0, 10));
        cardTable.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pHead = new JPanel(new BorderLayout());
        pHead.setOpaque(false);
        pHead.add(UI.h2("Danh sách phiếu tiếp nhận sửa chữa"), BorderLayout.WEST);
        pHead.add(lblSoLuong, BorderLayout.EAST);
        cardTable.add(pHead, BorderLayout.NORTH);

        // Thiết lập bảng
        tblPhieu.setRowHeight(36);
        tblPhieu.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblPhieu.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblPhieu.getColumnModel().getColumn(2).setPreferredWidth(145);
        tblPhieu.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblPhieu.getColumnModel().getColumn(4).setPreferredWidth(155);
        tblPhieu.getColumnModel().getColumn(5).setPreferredWidth(160);
        tblPhieu.getColumnModel().getColumn(6).setPreferredWidth(115);
        tblPhieu.getColumnModel().getColumn(7).setPreferredWidth(150);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblPhieu.getColumnModel().getColumn(0).setCellRenderer(centerRender);

        tblPhieu.getColumnModel().getColumn(7).setCellRenderer(new TrangThaiBadgeRenderer());

        JScrollPane scroll = new JScrollPane(tblPhieu);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        cardTable.add(scroll, BorderLayout.CENTER);

        // Thanh phân trang 10 phiếu / trang
        JPanel pFooter = new JPanel(new BorderLayout());
        pFooter.setOpaque(false);
        pFooter.add(lblPaging, BorderLayout.WEST);
        JPanel pPageBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pPageBtns.setOpaque(false);
        btnTrangTruoc.setPreferredSize(new Dimension(92, 32));
        btnTrangSau.setPreferredSize(new Dimension(92, 32));
        btnTrangTruoc.setEnabled(false);
        btnTrangSau.setEnabled(false);
        pPageBtns.add(btnTrangTruoc);
        pPageBtns.add(btnTrangSau);
        pFooter.add(pPageBtns, BorderLayout.EAST);
        cardTable.add(pFooter, BorderLayout.SOUTH);

        pMain.add(cardTable, BorderLayout.CENTER);
        body.add(pMain, BorderLayout.CENTER);
    }

    private void initShortcuts() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "themPhieuF2");
        am.put("themPhieuF2", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moModalLapPhieu(null, null);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoiF5");
        am.put("lamMoiF5", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });
    }

    public void loadData() {
        String kw = txtTimKiem.getText() == null ? "" : txtTimKiem.getText().trim();
        int idx = cboLocTrangThai.getSelectedIndex();

        // idx 0: "-- Lọc theo trạng thái --" (mặc định chưa chọn lọc)
        // idx 1: "Tất cả trạng thái" (lấy toàn bộ phiếu)
        // idx 2..9: từng trạng thái cụ thể
        TrangThaiPhieu tt = switch (idx) {
            case 2 -> TrangThaiPhieu.DANG_KIEM_TRA;
            case 3 -> TrangThaiPhieu.CHO_BAO_GIA;
            case 4 -> TrangThaiPhieu.CHO_SUA;
            case 5 -> TrangThaiPhieu.DANG_SUA;
            case 6 -> TrangThaiPhieu.CHO_LINH_KIEN;
            case 7 -> TrangThaiPhieu.HOAN_TAT;
            case 8 -> TrangThaiPhieu.DA_THANH_TOAN;
            case 9 -> TrangThaiPhieu.DA_HUY;
            default -> null;
        };

        if (kw.isEmpty() && idx <= 0) {
            dsPhieu = new ArrayList<>();
            currentPage = 1;
            modelPhieu.setRowCount(0);
            btnXemChiTiet.setEnabled(false);
            btnSuaPhieu.setEnabled(false);
            btnTrangTruoc.setEnabled(false);
            btnTrangSau.setEnabled(false);
            lblPaging.setText("Trang 1 / 1");
            lblSoLuong.setText("Nhập từ khóa hoặc chọn trạng thái để tra cứu phiếu tiếp nhận.");
            return;
        }

        lblSoLuong.setText("Đang tải dữ liệu...");
        btnXemChiTiet.setEnabled(false);
        btnSuaPhieu.setEnabled(false);

        try {
            dsPhieu = phieuBus.layDanhSachChoTiepNhanVien(kw, tt, null, null);
            currentPage = 1;
            hienThiLenBang();
        } catch (Exception ex) {
            lblSoLuong.setText("Lỗi nạp dữ liệu: " + ex.getMessage());
        }
    }

    private PhieuTiepNhanSuaChuaRow getRowAtTableIndex(int tableRow) {
        if (tableRow < 0 || dsPhieu == null) return null;
        int globalIdx = (currentPage - 1) * PAGE_SIZE + tableRow;
        if (globalIdx < 0 || globalIdx >= dsPhieu.size()) return null;
        return dsPhieu.get(globalIdx);
    }

    private void hienThiLenBang() {
        modelPhieu.setRowCount(0);

        if (dsPhieu == null || dsPhieu.isEmpty()) {
            lblSoLuong.setText("Không tìm thấy phiếu tiếp nhận nào phù hợp.");
            lblPaging.setText("Trang 1 / 1 (0 phiếu)");
            btnTrangTruoc.setEnabled(false);
            btnTrangSau.setEnabled(false);
            btnXemChiTiet.setEnabled(false);
            btnSuaPhieu.setEnabled(false);
            return;
        }

        int total = dsPhieu.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        if (currentPage > totalPages) currentPage = totalPages;
        if (currentPage < 1) currentPage = 1;

        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, total);

        for (int i = start; i < end; i++) {
            PhieuTiepNhanSuaChuaRow row = dsPhieu.get(i);
            modelPhieu.addRow(new Object[]{
                    i + 1,
                    row.maPhieu(),
                    row.ngayGioTiepNhan() != null ? row.ngayGioTiepNhan().format(TIME_FMT) : "--",
                    row.bienSo() != null ? row.bienSo() : "--",
                    row.thongTinXe() != null ? row.thongTinXe() : "--",
                    row.tenKH() != null ? row.tenKH() : "--",
                    row.sdtKH() != null ? row.sdtKH() : "--",
                    row.trangThai() != null ? row.trangThai() : "DANG_KIEM_TRA"
            });
        }

        lblSoLuong.setText(String.format("Hiển thị %d–%d / %d phiếu tiếp nhận", start + 1, end, total));
        lblPaging.setText(String.format("Trang %d / %d (tối đa %d phiếu/trang)", currentPage, totalPages, PAGE_SIZE));
        btnTrangTruoc.setEnabled(currentPage > 1);
        btnTrangSau.setEnabled(currentPage < totalPages);
        btnXemChiTiet.setEnabled(false);
        btnSuaPhieu.setEnabled(false);
    }

    public void apDungBoLocTuNgoai(TrangThaiPhieu tt, String tuKhoa) {
        if (tt != null) {
            switch (tt) {
                case DANG_KIEM_TRA -> cboLocTrangThai.setSelectedIndex(2);
                case CHO_BAO_GIA -> cboLocTrangThai.setSelectedIndex(3);
                case CHO_SUA -> cboLocTrangThai.setSelectedIndex(4);
                case DANG_SUA -> cboLocTrangThai.setSelectedIndex(5);
                case CHO_LINH_KIEN -> cboLocTrangThai.setSelectedIndex(6);
                case HOAN_TAT -> cboLocTrangThai.setSelectedIndex(7);
                case DA_THANH_TOAN -> cboLocTrangThai.setSelectedIndex(8);
                case DA_HUY -> cboLocTrangThai.setSelectedIndex(9);
            }
        } else {
            cboLocTrangThai.setSelectedIndex(1);
        }

        if (tuKhoa != null) {
            txtTimKiem.setText(tuKhoa);
        }

        loadData();
    }

    public void moModalLapPhieu(KhachHang kh, Xe xe) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        LapPhieuModalDialog dlg = new LapPhieuModalDialog(parent, kh, xe);
        dlg.setVisible(true);
        if (dlg.isThanhCong()) {
            loadData();
        }
    }

    public void moModalXemChiTiet(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return;
        Window parent = SwingUtilities.getWindowAncestor(this);
        ChiTietPhieuModalDialog dlg = new ChiTietPhieuModalDialog(parent, maPhieu, this::loadData);
        dlg.setVisible(true);
    }

    private void onXemChiTietSelected() {
        PhieuTiepNhanSuaChuaRow item = getRowAtTableIndex(tblPhieu.getSelectedRow());
        if (item == null) return;
        moModalXemChiTiet(item.maPhieu());
    }

    public void moModalSuaPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return;
        try {
            PhieuTiepNhanSuaChua p = phieuBus.layThongTinPhieu(maPhieu);
            if (p == null) {
                Msg.error(this, "Không tìm thấy thông tin phiếu " + maPhieu);
                return;
            }
            if (p.getTrangThai() != TrangThaiPhieu.DANG_KIEM_TRA && p.getTrangThai() != TrangThaiPhieu.CHO_BAO_GIA) {
                Msg.error(this, "Chỉ cho phép sửa phiếu ở trạng thái 'Đang kiểm tra' hoặc 'Chờ xác nhận báo giá'.");
                return;
            }
            Window parent = SwingUtilities.getWindowAncestor(this);
            SuaPhieuModalDialog dlg = new SuaPhieuModalDialog(parent, p, this::loadData);
            dlg.setVisible(true);
        } catch (Exception ex) {
            Msg.error(this, "Lỗi mở form sửa phiếu: " + ex.getMessage());
        }
    }

    private void onSuaPhieuSelected() {
        PhieuTiepNhanSuaChuaRow item = getRowAtTableIndex(tblPhieu.getSelectedRow());
        if (item == null) return;
        moModalSuaPhieu(item.maPhieu());
    }

    private void onDuyetBaoGiaNhanh(PhieuTiepNhanSuaChuaRow row) {
        if (row == null) return;
        if (!Msg.confirm(this, "Xác nhận khách đã duyệt báo giá cho phiếu " + row.maPhieu() + " (" + row.bienSo() + ")?\nPhiếu sẽ chuyển sang trạng thái Chờ sửa chữa.")) {
            return;
        }
        try {
            new PhieuTiepNhanSuaChuaBus().duyetBaoGia(row.maPhieu());
            Msg.info(this, "Đã duyệt báo giá. Phiếu " + row.maPhieu() + " đã chuyển sang Chờ sửa chữa.");
            loadData();
        } catch (Exception ex) {
            Msg.error(this, "Lỗi duyệt báo giá: " + ex.getMessage());
        }
    }

    private void onHuyPhieuNhanh(PhieuTiepNhanSuaChuaRow row) {
        if (row == null) return;
        String lyDo = JOptionPane.showInputDialog(
                this,
                "Nhập lý do hủy phiếu " + row.maPhieu() + " (" + row.bienSo() + "):",
                "Hủy phiếu tiếp nhận",
                JOptionPane.WARNING_MESSAGE);
        if (lyDo == null) return;
        try {
            new PhieuTiepNhanSuaChuaBus().huyPhieu(row.maPhieu(), lyDo);
            Msg.info(this, "Đã hủy phiếu " + row.maPhieu() + ".");
            loadData();
        } catch (Exception ex) {
            Msg.error(this, "Lỗi hủy phiếu: " + ex.getMessage());
        }
    }

    private void showRowContextMenu(MouseEvent e) {
        Point pt = e.getPoint();
        int rowIdx = tblPhieu.rowAtPoint(pt);
        PhieuTiepNhanSuaChuaRow row = getRowAtTableIndex(rowIdx);
        if (row == null) return;
        tblPhieu.setRowSelectionInterval(rowIdx, rowIdx);
        String tt = row.trangThai() != null ? row.trangThai() : "";
        boolean editable = TrangThaiPhieu.DANG_KIEM_TRA.name().equals(tt)
                || TrangThaiPhieu.CHO_BAO_GIA.name().equals(tt);
        boolean canCancel = TrangThaiPhieu.DANG_KIEM_TRA.name().equals(tt)
                || TrangThaiPhieu.CHO_BAO_GIA.name().equals(tt)
                || TrangThaiPhieu.CHO_SUA.name().equals(tt);

        JPopupMenu menu = new JPopupMenu();
        boolean isChoBaoGia = TrangThaiPhieu.CHO_BAO_GIA.name().equals(tt);
        JMenuItem miDetail = new JMenuItem(isChoBaoGia
                ? "Xem báo giá & Phân công KTV"
                : "Xem chi tiết phiếu");
        miDetail.addActionListener(ev -> moModalXemChiTiet(row.maPhieu()));
        menu.add(miDetail);

        boolean isPostInspection = isChoBaoGia
                || TrangThaiPhieu.CHO_SUA.name().equals(tt)
                || TrangThaiPhieu.DANG_SUA.name().equals(tt)
                || TrangThaiPhieu.CHO_LINH_KIEN.name().equals(tt);
        JMenuItem miEdit = new JMenuItem(isPostInspection
                ? "Sửa phiếu / Điều chỉnh dịch vụ"
                : "Sửa thông tin / Phân công KTV");
        miEdit.setEnabled(editable);
        miEdit.addActionListener(ev -> moModalSuaPhieu(row.maPhieu()));
        menu.add(miEdit);

        if (TrangThaiPhieu.HOAN_TAT.name().equals(tt)) {
            menu.addSeparator();
            JMenuItem miPay = new JMenuItem("Thanh toán / Lập hóa đơn");
            miPay.addActionListener(ev -> {
                ThanhToanHoaDonModalDialog dlg = new ThanhToanHoaDonModalDialog(
                        SwingUtilities.getWindowAncestor(this), row.maPhieu(), this::loadData);
                dlg.setVisible(true);
            });
            menu.add(miPay);
        }

        if (canCancel) {
            menu.addSeparator();
            JMenuItem miCancel = new JMenuItem("Hủy phiếu tiếp nhận");
            miCancel.setForeground(Theme.DANGER);
            miCancel.addActionListener(ev -> onHuyPhieuNhanh(row));
            menu.add(miCancel);
        }

        menu.show(tblPhieu, pt.x, pt.y);
    }

    @Override
    public void onShow() {
        loadData();
        Object payload = Navigator.consumePayload();
        if (payload instanceof Xe xe) {
            moModalLapPhieu(xe.getKhachHang(), xe);
        } else if (payload instanceof String maPhieu) {
            moModalXemChiTiet(maPhieu);
        }
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnTim.addActionListener(e -> loadData());

        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            cboLocTrangThai.setSelectedIndex(0);
            loadData();
        });

        cboLocTrangThai.addActionListener(e -> loadData());

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loadData();
                }
            }
        });

        btnTrangTruoc.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                hienThiLenBang();
            }
        });

        btnTrangSau.addActionListener(e -> {
            int totalPages = Math.max(1, (int) Math.ceil(dsPhieu.size() / (double) PAGE_SIZE));
            if (currentPage < totalPages) {
                currentPage++;
                hienThiLenBang();
            }
        });

        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            PhieuTiepNhanSuaChuaRow item = getRowAtTableIndex(tblPhieu.getSelectedRow());
            boolean coChon = (item != null);
            btnXemChiTiet.setEnabled(coChon);
            boolean coSua = false;
            if (coChon) {
                String tt = item.trangThai();
                btnXemChiTiet.setText(TrangThaiPhieu.CHO_BAO_GIA.name().equals(tt)
                        ? "Xem báo giá & Phân công"
                        : "Xem chi tiết");
                coSua = TrangThaiPhieu.DANG_KIEM_TRA.name().equals(tt)
                        || TrangThaiPhieu.CHO_BAO_GIA.name().equals(tt);
            } else {
                btnXemChiTiet.setText("Xem chi tiết");
            }
            btnSuaPhieu.setEnabled(coSua);
        });

        tblPhieu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && tblPhieu.getSelectedRow() >= 0) {
                    onXemChiTietSelected();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showRowContextMenu(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showRowContextMenu(e);
                }
            }
        });

        btnXemChiTiet.addActionListener(e -> onXemChiTietSelected());
        btnSuaPhieu.addActionListener(e -> onSuaPhieuSelected());
        btnThemPhieu.addActionListener(e -> moModalLapPhieu(null, null));
    }

    // =========================================================================
    // CELL RENDERER TRẠNG THÁI BADGE BO GÓC MÀU SẮC
    // =========================================================================
    private static class TrangThaiBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String val = value != null ? value.toString() : "";
            JLabel lbl = new JLabel();
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setOpaque(true);

            String text;
            Color bg;
            Color fg;

            switch (val) {
                case "DANG_KIEM_TRA" -> {
                    text = "Đang kiểm tra";
                    bg = new Color(0xEFF6FF);
                    fg = new Color(0x1D4ED8);
                }
                case "CHO_BAO_GIA" -> {
                    text = "Chờ xác nhận báo giá";
                    bg = new Color(0xFFFBEB);
                    fg = new Color(0xB45309);
                }
                case "CHO_SUA" -> {
                    text = "Chờ sửa chữa";
                    bg = new Color(0xFEF3C7);
                    fg = new Color(0x92400E);
                }
                case "DANG_SUA" -> {
                    text = "Đang sửa chữa";
                    bg = new Color(0xDBEAFE);
                    fg = new Color(0x1E40AF);
                }
                case "CHO_LINH_KIEN" -> {
                    text = "Chờ linh kiện";
                    bg = new Color(0xF3E8FF);
                    fg = new Color(0x6B21A8);
                }
                case "HOAN_TAT" -> {
                    text = "Hoàn tất";
                    bg = new Color(0xD1FAE5);
                    fg = new Color(0x065F46);
                }
                case "DA_THANH_TOAN" -> {
                    text = "Đã thanh toán";
                    bg = new Color(0xE0F2FE);
                    fg = new Color(0x0369A1);
                }
                case "DA_HUY" -> {
                    text = "Đã hủy";
                    bg = new Color(0xFEE2E2);
                    fg = new Color(0xB91C1C);
                }
                default -> {
                    text = val;
                    bg = new Color(0xF1F5F9);
                    fg = new Color(0x475569);
                }
            }

            lbl.setText(text);
            lbl.setBackground(bg);
            lbl.setForeground(fg);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bg, 1),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)
            ));

            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
            if (isSelected) {
                wrapper.setBackground(table.getSelectionBackground());
            } else {
                wrapper.setBackground(table.getBackground());
            }
            wrapper.add(lbl);
            return wrapper;
        }
    }
}

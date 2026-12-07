package gui.panel;

import com.formdev.flatlaf.FlatClientProperties;
import dao.PhuTungDao;
import entity.PhuTung;
import gui.Navigator;
import gui.Screen;
import gui.component.BasePanel;
import gui.component.Msg;
import gui.component.StatCard;
import gui.component.Theme;
import gui.component.UI;
import util.Fmt;
import util.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Màn hình Tra cứu phụ tùng dành riêng cho Kỹ thuật viên (chỉ xem).
 * Hiển thị đầy đủ thông tin danh mục phụ tùng, tồn kho, vị trí lưu kho, giá tham khảo
 * và hỗ trợ chuyển nhanh sang màn hình Yêu cầu cấp phụ tùng với món đang chọn.
 */
public final class TraCuuPhuTungKTVPanel extends BasePanel {

    private final PhuTungDao phuTungDao = new PhuTungDao();

    private final List<PhuTung> allParts = new ArrayList<>();
    private final List<PhuTung> visibleParts = new ArrayList<>();

    // Top actions & KPI cards
    private final JButton btnLamMoi = UI.secondaryButton("Làm mới");
    private final JButton btnYeuCauCap = UI.primaryButton("+ Yêu cầu cấp phụ tùng này");
    private final StatCard cardTongPT = new StatCard("Tổng phụ tùng", "0", "Danh mục phụ tùng hiện có");
    private final StatCard cardConHang = new StatCard("Còn hàng", "0", "Sẵn sàng xuất kho thi công");
    private final StatCard cardCanhBaoTon = new StatCard("Sắp hết / Hết hàng", "0", "Cần lưu ý khi đề xuất");

    // Search & Filters
    private final JTextField txtTimPhuTung = new JTextField();
    private final JComboBox<String> cboLoaiPT = new JComboBox<>(new String[]{"Tất cả loại"});
    private final JComboBox<String> cboTinhTrangTon = new JComboBox<>(
            new String[]{"Tất cả tình trạng", "Còn hàng", "Sắp hết", "Hết hàng"});

    // Table & Detail
    private final DefaultTableModel modelPhuTung = UI.readOnlyModel(
            "Mã PT", "Tên phụ tùng", "Loại phụ tùng", "ĐVT",
            "Tồn kho", "Tối thiểu", "Giá bán", "Vị trí lưu kho", "Bảo hành", "Tình trạng");
    private final JTable tblPhuTung = UI.table(modelPhuTung);
    private final JLabel lblSoKetQua = UI.muted("0 phụ tùng");
    private final JLabel lblChiTietPT = UI.muted("Chọn một phụ tùng trong bảng để xem thông tin chi tiết.");

    private boolean suppressFilterEvents = false;

    public TraCuuPhuTungKTVPanel() {
        super("KHÔNG GIAN KỸ THUẬT VIÊN",
                "Tra cứu phụ tùng",
                "Tra cứu danh mục phụ tùng, tồn kho, vị trí lưu kho và giá bán tham khảo (chỉ xem).");

        btnYeuCauCap.setEnabled(false);
        actions.add(btnLamMoi);
        actions.add(btnYeuCauCap);

        buildUI();
        initEvents();
    }

    @Override
    public void onShow() {
        reloadData();
    }

    private void buildUI() {
        JPanel root = new JPanel();
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        // 1. 3 KPI Cards
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        stats.add(cardTongPT);
        stats.add(cardConHang);
        stats.add(cardCanhBaoTon);
        root.add(stats);
        root.add(Box.createVerticalStrut(16));

        // 2. Card Tra cứu & Bảng phụ tùng toàn chiều rộng
        JComponent lookupCard = buildLookupCard();
        lookupCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(lookupCard);

        body.add(root, BorderLayout.CENTER);
    }

    private JComponent buildLookupCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Filter row
        JPanel filterRow = new JPanel(new GridBagLayout());
        filterRow.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);

        txtTimPhuTung.setFont(Theme.font(Font.PLAIN, 13));
        txtTimPhuTung.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Tìm kiếm theo mã PT, tên phụ tùng, loại phụ tùng, vị trí kho...");
        txtTimPhuTung.putClientProperty(FlatClientProperties.STYLE, "arc:8; margin:4,10,4,10; borderColor:#D5DBE5");
        txtTimPhuTung.setPreferredSize(new Dimension(320, 36));
        g.gridx = 0;
        g.weightx = 1.0;
        filterRow.add(txtTimPhuTung, g);

        cboLoaiPT.setFont(Theme.font(Font.PLAIN, 13));
        cboLoaiPT.setPreferredSize(new Dimension(190, 36));
        g.gridx = 1;
        g.weightx = 0;
        filterRow.add(cboLoaiPT, g);

        cboTinhTrangTon.setFont(Theme.font(Font.PLAIN, 13));
        cboTinhTrangTon.setPreferredSize(new Dimension(170, 36));
        g.gridx = 2;
        g.insets = new Insets(0, 0, 0, 0);
        filterRow.add(cboTinhTrangTon, g);

        card.add(filterRow, BorderLayout.NORTH);

        // Table
        tblPhuTung.setRowHeight(34);
        tblPhuTung.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhuTung.getColumnModel().getColumn(0).setPreferredWidth(85);
        tblPhuTung.getColumnModel().getColumn(1).setPreferredWidth(230);
        tblPhuTung.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblPhuTung.getColumnModel().getColumn(3).setPreferredWidth(65);
        tblPhuTung.getColumnModel().getColumn(4).setPreferredWidth(75);
        tblPhuTung.getColumnModel().getColumn(5).setPreferredWidth(75);
        tblPhuTung.getColumnModel().getColumn(6).setPreferredWidth(110);
        tblPhuTung.getColumnModel().getColumn(7).setPreferredWidth(120);
        tblPhuTung.getColumnModel().getColumn(8).setPreferredWidth(85);
        tblPhuTung.getColumnModel().getColumn(9).setPreferredWidth(105);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblPhuTung.getColumnModel().getColumn(3).setCellRenderer(centerRender);
        tblPhuTung.getColumnModel().getColumn(4).setCellRenderer(centerRender);
        tblPhuTung.getColumnModel().getColumn(5).setCellRenderer(centerRender);
        tblPhuTung.getColumnModel().getColumn(8).setCellRenderer(centerRender);

        DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
        rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
        tblPhuTung.getColumnModel().getColumn(6).setCellRenderer(rightRender);

        tblPhuTung.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(Theme.font(Font.BOLD, 12));
                String val = value != null ? value.toString() : "";
                if (!isSelected) {
                    if ("Hết hàng".equals(val)) {
                        lbl.setForeground(new Color(0xB91C1C));
                        lbl.setBackground(new Color(0xFEE2E2));
                    } else if ("Sắp hết".equals(val)) {
                        lbl.setForeground(new Color(0xB45309));
                        lbl.setBackground(new Color(0xFEF3C7));
                    } else {
                        lbl.setForeground(new Color(0x15803D));
                        lbl.setBackground(new Color(0xDCFCE7));
                    }
                }
                return lbl;
            }
        });

        JScrollPane sp = new JScrollPane(tblPhuTung);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.setPreferredSize(new Dimension(0, 380));
        card.add(sp, BorderLayout.CENTER);

        // Bottom: Count + Selected Part Detail Box
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(lblSoKetQua, BorderLayout.NORTH);

        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(new Color(0xF8FAFC));
        detailBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        lblChiTietPT.setFont(Theme.font(Font.PLAIN, 13));
        detailBox.add(lblChiTietPT, BorderLayout.CENTER);
        bottom.add(detailBox, BorderLayout.SOUTH);

        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void reloadData() {
        suppressFilterEvents = true;
        try {
            allParts.clear();
            allParts.addAll(phuTungDao.findAll());

            Object prevLoai = cboLoaiPT.getSelectedItem();
            Set<String> loaiSet = new LinkedHashSet<>();
            for (PhuTung pt : allParts) {
                if (pt.getLoaiPhuTung() != null && !pt.getLoaiPhuTung().isBlank()) {
                    loaiSet.add(pt.getLoaiPhuTung().trim());
                }
            }
            cboLoaiPT.removeAllItems();
            cboLoaiPT.addItem("Tất cả loại");
            for (String l : loaiSet) cboLoaiPT.addItem(l);
            if (prevLoai != null) cboLoaiPT.setSelectedItem(prevLoai);
        } catch (Exception ex) {
            Msg.error(this, "Không thể tải danh mục phụ tùng từ CSDL:\n" + ex.getMessage());
        } finally {
            suppressFilterEvents = false;
        }

        applyFilters();
        updateStats();
    }

    private void applyFilters() {
        String kw = normalize(txtTimPhuTung.getText());
        String loai = String.valueOf(cboLoaiPT.getSelectedItem());
        String status = String.valueOf(cboTinhTrangTon.getSelectedItem());

        visibleParts.clear();
        modelPhuTung.setRowCount(0);
        for (PhuTung pt : allParts) {
            String tt = tinhTrangTon(pt);
            if (!"Tất cả loại".equals(loai)
                    && !loai.equalsIgnoreCase(pt.getLoaiPhuTung() != null ? pt.getLoaiPhuTung().trim() : "")) {
                continue;
            }
            if (!"Tất cả tình trạng".equals(status) && !status.equals(tt)) {
                continue;
            }
            if (!kw.isBlank()) {
                String haystack = normalize(pt.getMaPhuTung() + " " + pt.getTenPhuTung() + " "
                        + pt.getLoaiPhuTung() + " " + pt.getViTriLuuKho());
                if (!haystack.contains(kw)) continue;
            }
            visibleParts.add(pt);
            modelPhuTung.addRow(new Object[]{
                    pt.getMaPhuTung(),
                    pt.getTenPhuTung(),
                    pt.getLoaiPhuTung() != null ? pt.getLoaiPhuTung() : "—",
                    pt.getDonViTinh() != null ? pt.getDonViTinh() : "—",
                    pt.getSoLuongTon(),
                    pt.getTonKhoToiThieu(),
                    pt.getDonGiaBan() != null ? Fmt.money(pt.getDonGiaBan()) : "0 đ",
                    pt.getViTriLuuKho() != null && !pt.getViTriLuuKho().isBlank() ? pt.getViTriLuuKho() : "Chưa cập nhật",
                    pt.getThoiGianBaoHanh() > 0 ? pt.getThoiGianBaoHanh() + " tháng" : "Không",
                    tt
            });
        }
        lblSoKetQua.setText("Hiển thị " + visibleParts.size() + " / " + allParts.size() + " phụ tùng");
        onPartSelected();
    }

    private void onPartSelected() {
        int row = tblPhuTung.getSelectedRow();
        if (row < 0 || row >= visibleParts.size()) {
            lblChiTietPT.setText("Chọn một phụ tùng trong bảng để xem thông tin chi tiết.");
            btnYeuCauCap.setEnabled(false);
            return;
        }
        PhuTung pt = visibleParts.get(row);
        String vt = pt.getViTriLuuKho() != null && !pt.getViTriLuuKho().isBlank() ? pt.getViTriLuuKho() : "Chưa cập nhật";
        String gia = pt.getDonGiaBan() != null ? Fmt.money(pt.getDonGiaBan()) : "0 đ";
        String bh = pt.getThoiGianBaoHanh() > 0 ? pt.getThoiGianBaoHanh() + " tháng" : "Không bảo hành";
        lblChiTietPT.setText(String.format(
                "<html><b>%s - %s</b> &nbsp;|&nbsp; Loại: <b>%s</b> &nbsp;|&nbsp; Vị trí kho: <b>%s</b> "
                        + "&nbsp;|&nbsp; Tồn hiện tại: <b>%d %s</b> (Tối thiểu: %d) "
                        + "&nbsp;|&nbsp; Giá bán: <b>%s</b> &nbsp;|&nbsp; Bảo hành: <b>%s</b></html>",
                esc(pt.getMaPhuTung()), esc(pt.getTenPhuTung()), esc(pt.getLoaiPhuTung()), esc(vt),
                pt.getSoLuongTon(), esc(pt.getDonViTinh()), pt.getTonKhoToiThieu(), esc(gia), esc(bh)));
        btnYeuCauCap.setEnabled(true);
    }

    private void updateStats() {
        int conHang = 0;
        int canhBao = 0;
        for (PhuTung pt : allParts) {
            if (pt.getSoLuongTon() <= 0 || pt.getSoLuongTon() <= pt.getTonKhoToiThieu()) {
                canhBao++;
            } else {
                conHang++;
            }
        }
        cardTongPT.setValue(String.valueOf(allParts.size()), "Danh mục phụ tùng hiện có");
        cardConHang.setValue(String.valueOf(conHang), "Sẵn sàng xuất kho thi công");
        cardCanhBaoTon.setValue(String.valueOf(canhBao), "Cần lưu ý khi đề xuất");
    }

    private void openRequestForSelectedPart() {
        int row = tblPhuTung.getSelectedRow();
        if (row < 0 || row >= visibleParts.size()) {
            Navigator.go(Screen.YEU_CAU_PHU_TUNG);
            return;
        }
        Navigator.go(Screen.YEU_CAU_PHU_TUNG, visibleParts.get(row).getMaPhuTung());
    }

    private static String tinhTrangTon(PhuTung pt) {
        if (pt.getSoLuongTon() <= 0) return "Hết hàng";
        if (pt.getSoLuongTon() <= pt.getTonKhoToiThieu()) return "Sắp hết";
        return "Còn hàng";
    }

    private static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private static String esc(String value) {
        if (value == null || value.isBlank()) return "—";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static DocumentListener onDocChange(Runnable task) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { task.run(); }
            @Override public void removeUpdate(DocumentEvent e) { task.run(); }
            @Override public void changedUpdate(DocumentEvent e) { task.run(); }
        };
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnLamMoi.addActionListener(e -> reloadData());
        btnYeuCauCap.addActionListener(e -> openRequestForSelectedPart());

        txtTimPhuTung.getDocument().addDocumentListener(onDocChange(() -> {
            if (!suppressFilterEvents) applyFilters();
        }));
        cboLoaiPT.addActionListener(e -> {
            if (!suppressFilterEvents) applyFilters();
        });
        cboTinhTrangTon.addActionListener(e -> {
            if (!suppressFilterEvents) applyFilters();
        });

        tblPhuTung.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onPartSelected();
        });
        tblPhuTung.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblPhuTung.getSelectedRow() >= 0) {
                    openRequestForSelectedPart();
                }
            }
        });
    }
}

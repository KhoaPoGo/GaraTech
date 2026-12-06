package gui.dialog;

import bus.PhieuTiepNhanSuaChuaBus;
import com.formdev.flatlaf.FlatClientProperties;
import dao.NhanVienDao;
import dao.NhanVienDao.KtvWithLoad;
import dao.PhieuTiepNhanSuaChuaDao;
import entity.ChiTietDichVu;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhieuTiepNhanSuaChua;
import entity.Xe;
import gui.component.KtvCellSupport;
import gui.component.KtvCellSupport.KtvOption;
import gui.component.Msg;
import gui.component.Theme;
import gui.component.UI;
import util.Fmt;
import util.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình Phân công Kỹ thuật viên cho từng hạng mục sửa chữa sau khi xem báo giá.
 */
public final class PhanCongKtvModalDialog extends JDialog {

    private final String maPhieu;
    private final Runnable onConfirmedCallback;
    private final PhieuTiepNhanSuaChuaDao phieuDao = new PhieuTiepNhanSuaChuaDao();
    private final PhieuTiepNhanSuaChuaBus phieuBus = new PhieuTiepNhanSuaChuaBus();
    private final NhanVienDao nhanVienDao = new NhanVienDao();

    private PhieuTiepNhanSuaChua currentEntity;
    private List<KtvWithLoad> listKtv = new ArrayList<>();
    private boolean confirmed = false;

    private final JLabel lblTitle = UI.label("Phân công KTV theo từng hạng mục", Font.BOLD, 18, Theme.TEXT);
    private final JLabel lblSub = UI.muted(" ");

    private final DefaultTableModel modelDichVu = new DefaultTableModel(
            new String[]{"STT", "Mã DV", "Tên dịch vụ", "KTV phụ trách", "SL", "Ghi chú"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 3;
        }
    };
    private final JTable tblDichVu = UI.table(modelDichVu);
    private final JTextField txtGhiChuChoTho = new JTextField();
    private final JButton btnQuayLai = UI.secondaryButton("Quay lại");
    private final JButton btnXacNhan = UI.primaryButton("Xác nhận phân công & Chuyển Chờ sửa");

    public PhanCongKtvModalDialog(Window parent, String maPhieu, Runnable onConfirmedCallback) {
        super(parent, "Phân công KTV – " + maPhieu, ModalityType.APPLICATION_MODAL);
        this.maPhieu = maPhieu;
        this.onConfirmedCallback = onConfirmedCallback;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setPreferredSize(new Dimension(980, 560));
        setLayout(new BorderLayout());

        buildUI();
        loadTechnicians();
        loadData();
        initEvents();

        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Header
        JPanel pHead = new JPanel(new BorderLayout(0, 4));
        pHead.setOpaque(false);
        pHead.add(lblTitle, BorderLayout.NORTH);
        pHead.add(lblSub, BorderLayout.SOUTH);
        root.add(pHead, BorderLayout.NORTH);

        // Center card
        RoundedPanel card = new RoundedPanel(14, Theme.CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel pCardTop = new JPanel(new BorderLayout());
        pCardTop.setOpaque(false);
        pCardTop.add(UI.h2("Danh sách hạng mục dịch vụ cần phân công"), BorderLayout.WEST);
        pCardTop.add(UI.label("Click vào cột 'KTV phụ trách' để chọn thợ cho từng hạng mục",
                Font.ITALIC, 12, Theme.MUTED), BorderLayout.EAST);
        card.add(pCardTop, BorderLayout.NORTH);

        tblDichVu.setRowHeight(36);
        tblDichVu.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblDichVu.getColumnModel().getColumn(1).setPreferredWidth(85);
        tblDichVu.getColumnModel().getColumn(2).setPreferredWidth(260);
        tblDichVu.getColumnModel().getColumn(3).setPreferredWidth(230);
        tblDichVu.getColumnModel().getColumn(4).setPreferredWidth(50);
        tblDichVu.getColumnModel().getColumn(5).setPreferredWidth(180);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblDichVu.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        tblDichVu.getColumnModel().getColumn(4).setCellRenderer(centerRender);

        tblDichVu.getColumnModel().getColumn(3).setCellRenderer(KtvCellSupport.createRenderer((t, r) -> true));
        tblDichVu.getColumnModel().getColumn(3).setCellEditor(KtvCellSupport.createEditor(() -> listKtv));

        JScrollPane sp = new JScrollPane(tblDichVu);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(sp, BorderLayout.CENTER);

        // Ghi chú cho thợ
        JPanel pNote = new JPanel(new BorderLayout(10, 0));
        pNote.setOpaque(false);
        pNote.add(UI.label("Ghi chú cho thợ (nếu có):", Font.BOLD, 12, Theme.TEXT), BorderLayout.WEST);
        txtGhiChuChoTho.setFont(Theme.font(Font.PLAIN, 13));
        txtGhiChuChoTho.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "VD: Khách cần xe gấp trước 11h trưa, kiểm tra kỹ hệ thống phanh...");
        txtGhiChuChoTho.putClientProperty(FlatClientProperties.STYLE, "arc:8; margin:4,10,4,10; borderColor:#CBD5E1");
        txtGhiChuChoTho.setPreferredSize(new Dimension(0, 34));
        pNote.add(txtGhiChuChoTho, BorderLayout.CENTER);
        card.add(pNote, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        // Footer
        JPanel pFoot = new JPanel(new BorderLayout());
        pFoot.setOpaque(false);
        pFoot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));

        pFoot.add(btnQuayLai, BorderLayout.WEST);
        JPanel pRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pRight.setOpaque(false);
        btnXacNhan.setPreferredSize(new Dimension(270, 38));
        pRight.add(btnXacNhan);
        pFoot.add(pRight, BorderLayout.EAST);

        root.add(pFoot, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
    }

    private void loadTechnicians() {
        try {
            listKtv = nhanVienDao.findKyThuatVienKemTai();
        } catch (Exception ex) {
            listKtv = new ArrayList<>();
        }
    }

    private void loadData() {
        try {
            currentEntity = phieuDao.findById(maPhieu);
        } catch (Exception ex) {
            Msg.error(this, "Không thể tải thông tin phiếu " + maPhieu + ": " + ex.getMessage());
            return;
        }
        if (currentEntity == null) return;

        Xe xe = currentEntity.getXe();
        KhachHang kh = xe != null ? xe.getKhachHang() : null;
        String bienSo = xe != null && xe.getBienSo() != null ? xe.getBienSo() : "---";
        String tenKh = kh != null && kh.getHoTen() != null ? kh.getHoTen() : "---";
        lblSub.setText("Phiếu: " + maPhieu + "  |  Xe: " + bienSo + "  |  Khách hàng: " + tenKh
                + "  |  Tổng chi phí dự kiến: " + Fmt.money(currentEntity.tinhTongChiPhi()));
        if (txtGhiChuChoTho.getText().isBlank() && currentEntity.getGhiChuKyThuat() != null) {
            txtGhiChuChoTho.setText(currentEntity.getGhiChuKyThuat());
        }

        modelDichVu.setRowCount(0);
        int stt = 1;
        if (currentEntity.getChiTietDichVu() != null) {
            for (ChiTietDichVu ct : currentEntity.getChiTietDichVu()) {
                modelDichVu.addRow(new Object[]{
                        stt++,
                        ct.getDichVu() != null ? ct.getDichVu().getMaDichVu() : "",
                        ct.getDichVu() != null ? ct.getDichVu().getTenDichVu() : "",
                        findKtvOption(ct.getNhanVienKyThuat()),
                        ct.getSoLuong(),
                        ct.getGhiChu() != null ? ct.getGhiChu() : ""
                });
            }
        }
    }

    private KtvOption findKtvOption(NhanVien nv) {
        if (nv == null || nv.getMaNV() == null || nv.getMaNV().isBlank()) {
            return new KtvOption(null);
        }
        for (KtvWithLoad k : listKtv) {
            if (nv.getMaNV().equals(k.nhanVien().getMaNV())) {
                return new KtvOption(k);
            }
        }
        return new KtvOption(new KtvWithLoad(nv, 0));
    }

    private void handleConfirm() {
        if (tblDichVu.isEditing() && tblDichVu.getCellEditor() != null) {
            tblDichVu.getCellEditor().stopCellEditing();
        }
        List<String[]> assignments = new ArrayList<>();
        for (int i = 0; i < modelDichVu.getRowCount(); i++) {
            Object val = modelDichVu.getValueAt(i, 3);
            if (!(val instanceof KtvOption opt) || opt.maNV() == null) {
                String tenDv = String.valueOf(modelDichVu.getValueAt(i, 2));
                tblDichVu.setRowSelectionInterval(i, i);
                Msg.info(this, "Hạng mục \"" + tenDv + "\" chưa được phân công Kỹ thuật viên.\n"
                        + "Vui lòng chọn KTV tại cột 'KTV phụ trách' trước khi xác nhận.");
                return;
            }
            assignments.add(new String[]{String.valueOf(modelDichVu.getValueAt(i, 1)), opt.maNV()});
        }
        if (!Msg.confirm(this, "Xác nhận phân công KTV cho tất cả hạng mục và chuyển phiếu sang 'Chờ sửa chữa'?")) {
            return;
        }

        String ghiChu = txtGhiChuChoTho.getText();
        btnXacNhan.setEnabled(false);
        btnQuayLai.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (String[] pair : assignments) {
                    phieuBus.phanCongKtvChoDichVu(maPhieu, pair[0], pair[1]);
                }
                phieuBus.duyetBaoGia(maPhieu, ghiChu);
                return null;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnXacNhan.setEnabled(true);
                btnQuayLai.setEnabled(true);
                try {
                    get();
                    confirmed = true;
                    Msg.info(PhanCongKtvModalDialog.this,
                            "Đã phân công KTV thành công! Phiếu đã chuyển sang 'Chờ sửa chữa'.");
                    if (onConfirmedCallback != null) onConfirmedCallback.run();
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    Msg.error(PhanCongKtvModalDialog.this, cause.getMessage());
                }
            }
        }.execute();
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnQuayLai.addActionListener(e -> dispose());
        btnXacNhan.addActionListener(e -> handleConfirm());
    }
}

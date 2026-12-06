package gui.panel;

import dao.PhieuXuatKhoDao;
import dao.PhieuXuatKhoDao.ChiTietXuatKhoRow;
import dao.PhieuXuatKhoDao.PhieuXuatKhoRow;
import enums.TrangThaiXuatKho;
import gui.component.BasePanel;
import gui.component.Msg;
import util.Session;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình duyệt yêu cầu xuất kho phụ tùng từ Kỹ thuật viên.
 * Đồng bộ hoàn toàn với bảng PhieuXuatKho / ChiTietXuatKho qua PhieuXuatKhoDao.
 */
public class XuatKhoPanel extends BasePanel {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PhieuXuatKhoDao phieuXuatKhoDao = new PhieuXuatKhoDao();
    private final List<PhieuXuatKhoRow> dsPhieu = new ArrayList<>();

    private JTable tblYeuCau;
    private DefaultTableModel modelYeuCau;
    private JTable tblChiTiet;
    private DefaultTableModel modelChiTiet;
    private JLabel lblThongBao;
    private JButton btnRefresh;
    private JButton btnDuyet;
    private JButton btnTuChoi;

    private final DecimalFormat df = new DecimalFormat("#,### đ");

    public XuatKhoPanel() {
        super("Xuất kho", "Duyệt yêu cầu xuất kho từ KTV", "");
        initUI();
        initEvents();
        loadYeuCau();
    }

    @Override
    public void onShow() {
        loadYeuCau();
    }

    private void initUI() {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);
        JLabel lblTitle = new JLabel("Danh sách yêu cầu xuất phụ tùng từ Kỹ thuật viên");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        pnlTop.add(lblTitle, BorderLayout.WEST);

        JPanel pnlTopBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTopBtns.setOpaque(false);
        btnRefresh = new JButton("Tải lại");
        pnlTopBtns.add(btnRefresh);
        pnlTop.add(pnlTopBtns, BorderLayout.EAST);
        content.add(pnlTop, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.45);
        split.setBorder(null);

        String[] colsYC = {"Mã Phiếu Xuất", "Mã Phiếu SC", "KTV yêu cầu", "NV kho duyệt", "Ngày gửi", "Trạng thái"};
        modelYeuCau = new DefaultTableModel(colsYC, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblYeuCau = new JTable(modelYeuCau);
        tblYeuCau.setRowHeight(28);
        tblYeuCau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollYC = new JScrollPane(tblYeuCau);
        scrollYC.setBorder(new TitledBorder("1. Chọn phiếu xuất kho cần duyệt"));

        String[] colsCT = {"Mã PT", "Tên phụ tùng", "ĐVT", "SL Yêu cầu", "Tồn kho hiện tại", "Tồn sau xuất", "Đơn giá bán", "Kiểm tra tồn"};
        modelChiTiet = new DefaultTableModel(colsCT, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setRowHeight(28);
        tblChiTiet.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                try {
                    if (row >= 0 && row < table.getRowCount()) {
                        int sl = Integer.parseInt(table.getValueAt(row, 3).toString());
                        int ton = Integer.parseInt(table.getValueAt(row, 4).toString());
                        if (sl > ton) {
                            c.setForeground(new Color(220, 38, 38));
                            if (!isSelected) c.setBackground(new Color(254, 226, 226));
                        } else {
                            c.setForeground(new Color(22, 101, 52));
                            if (!isSelected) c.setBackground(Color.WHITE);
                        }
                    }
                } catch (Exception ignored) {}
                return c;
            }
        });
        JScrollPane scrollCT = new JScrollPane(tblChiTiet);
        scrollCT.setBorder(new TitledBorder("2. Chi tiết phụ tùng trong phiếu"));

        split.setTopComponent(scrollYC);
        split.setBottomComponent(scrollCT);
        content.add(split, BorderLayout.CENTER);

        JPanel pnlFoot = new JPanel(new BorderLayout());
        pnlFoot.setBackground(Color.WHITE);
        pnlFoot.setBorder(new EmptyBorder(10, 15, 10, 15));
        lblThongBao = new JLabel("Chọn 1 phiếu ở bảng trên để kiểm tra tồn kho.");
        lblThongBao.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtns.setOpaque(false);
        btnTuChoi = new JButton("Từ chối / Hủy");
        btnDuyet = new JButton("XÁC NHẬN DUYỆT XUẤT (TRANSACTION)");
        btnDuyet.setBackground(new Color(37, 99, 235));
        btnDuyet.setForeground(Color.WHITE);
        btnDuyet.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDuyet.setPreferredSize(new Dimension(300, 38));
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);

        pnlBtns.add(btnTuChoi);
        pnlBtns.add(btnDuyet);

        pnlFoot.add(lblThongBao, BorderLayout.WEST);
        pnlFoot.add(pnlBtns, BorderLayout.EAST);
        content.add(pnlFoot, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    private void loadYeuCau() {
        modelYeuCau.setRowCount(0);
        modelChiTiet.setRowCount(0);
        dsPhieu.clear();
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);
        lblThongBao.setText("Chọn 1 phiếu ở bảng trên để kiểm tra tồn kho.");
        lblThongBao.setForeground(Color.DARK_GRAY);

        try {
            dsPhieu.addAll(phieuXuatKhoDao.findAll());
            for (PhieuXuatKhoRow row : dsPhieu) {
                String ktv = row.tenKTVYeuCau() != null ? row.tenKTVYeuCau() : row.maKTVYeuCau();
                String nvKho = row.tenNVKho() != null ? row.tenNVKho() : "---";
                String ngay = row.ngayYeuCau() != null ? row.ngayYeuCau().format(TIME_FMT) : "";
                modelYeuCau.addRow(new Object[]{
                        row.maPhieuXK(),
                        row.maPhieuSC(),
                        ktv,
                        nvKho,
                        ngay,
                        row.trangThai()
                });
            }
        } catch (Exception e) {
            Msg.error(this, "Không thể tải danh sách yêu cầu xuất kho: " + e.getMessage());
        }
    }

    private void loadChiTiet(PhieuXuatKhoRow selectedRow) {
        modelChiTiet.setRowCount(0);
        boolean vuotTon = false;

        try {
            List<ChiTietXuatKhoRow> details = phieuXuatKhoDao.findDetailsByRequest(selectedRow.maPhieuXK());
            for (ChiTietXuatKhoRow ct : details) {
                int sl = ct.soLuongXuat();
                int ton = ct.soLuongTon();
                int tonSau = ton - sl;
                String kq = (sl > ton) ? "KHÔNG ĐỦ TỒN (Thiếu " + (sl - ton) + ")" : "Đủ tồn kho";
                if (sl > ton) vuotTon = true;

                modelChiTiet.addRow(new Object[]{
                        ct.maPhuTung(),
                        ct.tenPhuTung(),
                        ct.donViTinh(),
                        sl,
                        ton,
                        tonSau,
                        ct.donGiaXuat() != null ? df.format(ct.donGiaXuat()) : "0 đ",
                        kq
                });
            }
        } catch (Exception e) {
            Msg.error(this, "Không thể tải chi tiết phiếu xuất kho: " + e.getMessage());
            return;
        }

        String trangThai = selectedRow.trangThai() != null ? selectedRow.trangThai().trim() : "";
        boolean choXacNhan = TrangThaiXuatKho.CHO_XAC_NHAN.label().equalsIgnoreCase(trangThai);
        boolean daXuat = TrangThaiXuatKho.DA_XUAT_KHO.label().equalsIgnoreCase(trangThai);
        boolean daHuy = TrangThaiXuatKho.DA_HUY.label().equalsIgnoreCase(trangThai);

        if (daXuat) {
            btnDuyet.setEnabled(false);
            btnTuChoi.setEnabled(false);
            lblThongBao.setText("Phiếu này đã được xuất kho.");
            lblThongBao.setForeground(new Color(37, 99, 235));
        } else if (daHuy) {
            btnDuyet.setEnabled(false);
            btnTuChoi.setEnabled(false);
            lblThongBao.setText("Phiếu yêu cầu này đã bị hủy.");
            lblThongBao.setForeground(new Color(185, 28, 28));
        } else if (!choXacNhan) {
            btnDuyet.setEnabled(false);
            btnTuChoi.setEnabled(false);
            lblThongBao.setText("Trạng thái phiếu: " + trangThai);
            lblThongBao.setForeground(Color.DARK_GRAY);
        } else if (vuotTon) {
            btnDuyet.setEnabled(false);
            btnTuChoi.setEnabled(true);
            lblThongBao.setText("CẢNH BÁO: Phụ tùng vượt quá tồn kho! Đã khóa nút xác nhận.");
            lblThongBao.setForeground(new Color(220, 38, 38));
        } else if (modelChiTiet.getRowCount() > 0) {
            btnDuyet.setEnabled(true);
            btnTuChoi.setEnabled(true);
            lblThongBao.setText("Đủ tồn kho, có thể xác nhận duyệt xuất.");
            lblThongBao.setForeground(new Color(22, 163, 74));
        } else {
            btnDuyet.setEnabled(false);
            btnTuChoi.setEnabled(false);
            lblThongBao.setText("Phiếu này chưa có chi tiết phụ tùng.");
            lblThongBao.setForeground(Color.DARK_GRAY);
        }
    }

    private void duyetXuat() {
        int r = tblYeuCau.getSelectedRow();
        if (r < 0 || r >= dsPhieu.size()) return;
        PhieuXuatKhoRow row = dsPhieu.get(r);

        if (!Msg.confirm(this, "Xác nhận duyệt xuất kho phiếu " + row.maPhieuXK() + " và trừ tồn kho?")) return;

        String maNV = Session.maNV() != null ? Session.maNV() : "NV26004";
        try {
            phieuXuatKhoDao.approveExport(row.maPhieuXK(), maNV);
            Msg.info(this, "Đã duyệt xuất kho thành công!");
            loadYeuCau();
        } catch (Exception ex) {
            Msg.error(this, "Lỗi xuất kho (Đã Rollback): " + ex.getMessage());
        }
    }

    private void tuChoi() {
        int r = tblYeuCau.getSelectedRow();
        if (r < 0 || r >= dsPhieu.size()) return;
        PhieuXuatKhoRow row = dsPhieu.get(r);

        String lyDo = JOptionPane.showInputDialog(this,
                "Nhập lý do từ chối phiếu xuất " + row.maPhieuXK() + ":",
                "Từ chối yêu cầu xuất kho",
                JOptionPane.WARNING_MESSAGE);
        if (lyDo == null) return;

        String maNV = Session.maNV() != null ? Session.maNV() : "NV26004";
        try {
            phieuXuatKhoDao.rejectRequest(row.maPhieuXK(), maNV, lyDo.trim());
            Msg.info(this, "Đã hủy / từ chối phiếu xuất kho.");
            loadYeuCau();
        } catch (Exception ex) {
            Msg.error(this, "Lỗi: " + ex.getMessage());
        }
    }

    // =========================================================================
    // QUY TẮC BẮT BUỘC: TOÀN BỘ SỰ KIỆN NẰM TẠI initEvents() Ở CUỐI FILE
    // =========================================================================
    private void initEvents() {
        btnRefresh.addActionListener(e -> loadYeuCau());
        tblYeuCau.getSelectionModel().addListSelectionListener(e -> {
            int rowIdx = tblYeuCau.getSelectedRow();
            if (!e.getValueIsAdjusting() && rowIdx >= 0 && rowIdx < dsPhieu.size()) {
                loadChiTiet(dsPhieu.get(rowIdx));
            }
        });
        btnDuyet.addActionListener(e -> duyetXuat());
        btnTuChoi.addActionListener(e -> tuChoi());
    }
}

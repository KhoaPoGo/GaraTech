package gui.panel;

import dao.PhieuXuatKhoDao;
import enums.TrangThaiXuatKho;
import gui.component.UI;
import util.Session;
import gui.component.BasePanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

public class XuatKhoPanel extends BasePanel {

    private JTable tblYeuCau;
    private DefaultTableModel modelYeuCau;
    private JTable tblChiTiet;
    private DefaultTableModel modelChiTiet;
    private JLabel lblThongBao;
    private JButton btnDuyet, btnTuChoi;

    private final DecimalFormat df = new DecimalFormat("#,### đ");
    private final PhieuXuatKhoDao dao = new PhieuXuatKhoDao();
    private final DateTimeFormatter sdf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public XuatKhoPanel() {
        super("KHO", "Duyệt xuất kho", "Kiểm tra và xử lý yêu cầu phụ tùng của kỹ thuật viên.");
        initUI();
    }

    @Override public void onShow() {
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
        JButton btnRefresh = UI.secondaryButton("Tải lại");
        pnlTopBtns.add(btnRefresh);
        pnlTop.add(pnlTopBtns, BorderLayout.EAST);
        content.add(pnlTop, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.45);
        split.setBorder(null);

        String[] colsYC = {"Mã Phiếu Xuất", "Mã Phiếu SC", "Người lập / KTV", "Ngày yêu cầu", "Trạng thái"};
        modelYeuCau = new DefaultTableModel(colsYC, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblYeuCau = UI.table(modelYeuCau);
        tblYeuCau.setRowHeight(28);
        tblYeuCau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollYC = new JScrollPane(tblYeuCau);
        scrollYC.setBorder(new TitledBorder("1. Chọn phiếu xuất kho cần duyệt"));

        String[] colsCT = {"Mã PT", "Tên phụ tùng", "ĐVT", "SL Yêu cầu", "Tồn kho hiện tại", "Tồn sau xuất", "Đơn giá bán", "Kiểm tra tồn"};
        modelChiTiet = new DefaultTableModel(colsCT, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = UI.table(modelChiTiet);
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
        btnTuChoi = UI.dangerButton("Từ chối");
        btnDuyet = UI.primaryButton("Duyệt xuất kho");
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);

        pnlBtns.add(btnTuChoi);
        pnlBtns.add(btnDuyet);

        pnlFoot.add(lblThongBao, BorderLayout.WEST);
        pnlFoot.add(pnlBtns, BorderLayout.EAST);
        content.add(pnlFoot, BorderLayout.SOUTH);

        body.add(content, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadYeuCau());
        tblYeuCau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblYeuCau.getSelectedRow() != -1) {
                loadChiTiet(modelYeuCau.getValueAt(tblYeuCau.getSelectedRow(), 0).toString());
            }
        });
        btnDuyet.addActionListener(e -> duyetXuat());
        btnTuChoi.addActionListener(e -> tuChoi());
    }

    private void loadYeuCau() {
        modelYeuCau.setRowCount(0);
        modelChiTiet.setRowCount(0);
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);

        lblThongBao.setText("Chọn một phiếu để xem chi tiết.");
        try {
            for (var row : dao.findAll()) {
                modelYeuCau.addRow(new Object[]{row.maPhieuXK(), row.maPhieuSC(), row.tenKTVYeuCau(),
                        sdf.format(row.ngayYeuCau()), row.trangThai()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải yêu cầu xuất kho: " + e.getMessage());
        }
    }

    private void loadChiTiet(String maPX) {
        modelChiTiet.setRowCount(0);
        btnDuyet.setEnabled(false);
        btnTuChoi.setEnabled(false);
        int selected = tblYeuCau.getSelectedRow();
        boolean pending = TrangThaiXuatKho.CHO_XAC_NHAN.label().equals(modelYeuCau.getValueAt(selected, 4));
        boolean duTon = true;
        try {
            for (var item : dao.findDetailsByRequest(maPX)) {
                int conLai = item.soLuongTon() - item.soLuongXuat();
                if (conLai < 0) duTon = false;
                modelChiTiet.addRow(new Object[]{item.maPhuTung(), item.tenPhuTung(), item.donViTinh(),
                        item.soLuongXuat(), item.soLuongTon(), pending ? conLai : "—", df.format(item.donGiaXuat()),
                        pending ? (conLai < 0 ? "Thiếu " + (-conLai) : "Đủ tồn kho") : "Đã xử lý"});
            }
            btnTuChoi.setEnabled(pending);
            btnDuyet.setEnabled(pending && duTon && modelChiTiet.getRowCount() > 0);
            lblThongBao.setText(pending ? "Kiểm tra chi tiết trước khi duyệt." : "Phiếu đã được xử lý.");
        } catch (SQLException e) {
            lblThongBao.setText("Không tải được chi tiết phiếu.");
            JOptionPane.showMessageDialog(this, "Lỗi tải chi tiết: " + e.getMessage());
        }
    }

    private void duyetXuat() {
        int r = tblYeuCau.getSelectedRow();
        if (r < 0 || JOptionPane.showConfirmDialog(this, "Duyệt phiếu và trừ tồn kho?", "Duyệt xuất kho",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.approveExport(modelYeuCau.getValueAt(r, 0).toString(), Session.maNV());
            JOptionPane.showMessageDialog(this, "Đã duyệt xuất kho.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
        loadYeuCau();
    }

    private void tuChoi() {
        int r = tblYeuCau.getSelectedRow();
        if (r < 0) return;
        String reason = JOptionPane.showInputDialog(this, "Lý do từ chối");
        if (reason == null) return;
        try {
            boolean updated = dao.rejectRequest(modelYeuCau.getValueAt(r, 0).toString(), Session.maNV(), reason.trim());
            JOptionPane.showMessageDialog(this, updated ? "Đã từ chối phiếu." : "Phiếu đã được xử lý.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
        loadYeuCau();
    }
}

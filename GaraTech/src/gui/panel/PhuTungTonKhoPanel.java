package gui.panel;

import connectDB.ConnectDB;
import enums.Role;
import gui.component.BasePanel;
import gui.component.UI;
import gui.dialog.FormDialog;
import util.IdGenerator;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

public class PhuTungTonKhoPanel extends BasePanel {

    private JTextField txtSearch;
    private JButton btnThem, btnSua, btnLamMoi;
    private final JCheckBox chkDaNgung = new JCheckBox("Xem hàng đã ngừng kinh doanh");
    private final JButton btnTrangThai = UI.secondaryButton("Ngừng kinh doanh");
    private final JButton btnXoa = UI.secondaryButton("Xóa vĩnh viễn");
    private JTable tblPhuTung;
    private DefaultTableModel modelPhuTung;
    private JTable tblLichSu;
    private DefaultTableModel modelLichSu;
    private JLabel lblSubHistory;

    private final DecimalFormat dfMoney = new DecimalFormat("#,### đ");
    private final SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public PhuTungTonKhoPanel() {
        super("KHO", "Phụ tùng và tồn kho", "Tra cứu số lượng tồn và lịch sử nhập xuất theo phụ tùng.");
        initUI();
    }

    @Override
    public void onShow() {
        txtSearch.setText("");
        loadData();
    }

    private void initUI() {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 15, 15, 15));

        // Top Toolbar
        JPanel pnlTop = new JPanel(new BorderLayout(10, 0));
        pnlTop.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        txtSearch = new JTextField(20);
        txtSearch.setPreferredSize(new Dimension(220, 32));
        JButton btnTim = UI.secondaryButton("Tìm kiếm");
        btnLamMoi = UI.secondaryButton("Làm mới");
        pnlSearch.add(new JLabel("Tìm kiếm:"));
        pnlSearch.add(txtSearch);
        pnlSearch.add(btnTim);
        pnlSearch.add(btnLamMoi);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);
        btnThem = UI.primaryButton("+ Thêm phụ tùng");
        btnSua = UI.secondaryButton("Cập nhật");
        pnlActions.add(btnThem);
        pnlActions.add(btnSua);

        pnlActions.add(btnTrangThai);
        pnlActions.add(btnXoa);
        btnXoa.setVisible(false);
        chkDaNgung.setOpaque(false);
        pnlSearch.add(chkDaNgung);
        chkDaNgung.addActionListener(e -> {
            boolean daNgung = chkDaNgung.isSelected();
            btnThem.setVisible(!daNgung);
            btnSua.setVisible(!daNgung);
            btnXoa.setVisible(daNgung);
            btnTrangThai.setText(daNgung ? "Kinh doanh lại" : "Ngừng kinh doanh");
            txtSearch.setText("");
            loadData();
        });
        btnTrangThai.addActionListener(e -> doiTrangThai(false));
        btnXoa.addActionListener(e -> doiTrangThai(true));
        if (Session.is(Role.KY_THUAT_VIEN)) {
            chkDaNgung.setVisible(false);
            btnTrangThai.setVisible(false);
            btnThem.setVisible(false);
            btnSua.setVisible(false);
        }

        pnlTop.add(pnlSearch, BorderLayout.NORTH);
        pnlTop.add(pnlActions, BorderLayout.SOUTH);
        content.add(pnlTop, BorderLayout.NORTH);

        // Center Split Pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(null);

        String[] colsPT = {"Mã PT", "Tên phụ tùng", "Loại PT", "ĐVT", "Tồn kho", "Mức cảnh báo", "Giá nhập", "Giá bán", "Vị trí", "Tình trạng"};
        modelPhuTung = new DefaultTableModel(colsPT, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPhuTung = UI.table(modelPhuTung);
        tblPhuTung.setRowHeight(28);
        tblPhuTung.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblPhuTung.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                String val = value != null ? value.toString() : "";
                if (!isSelected) {
                    if ("Ngừng kinh doanh".equals(val)) {
                        lbl.setForeground(Color.DARK_GRAY);
                        lbl.setBackground(new Color(235, 235, 235));
                    } else if ("Hết hàng".equals(val)) {
                        lbl.setForeground(new Color(220, 38, 38));
                        lbl.setBackground(new Color(254, 226, 226));
                    } else if ("Sắp hết".equals(val)) {
                        lbl.setForeground(new Color(217, 119, 6));
                        lbl.setBackground(new Color(254, 243, 199));
                    } else {
                        lbl.setForeground(new Color(22, 163, 74));
                        lbl.setBackground(new Color(220, 252, 231));
                    }
                }
                return lbl;
            }
        });
        JScrollPane scrollPT = new JScrollPane(tblPhuTung);
        scrollPT.setBorder(new TitledBorder("Danh sách phụ tùng & tồn kho"));

        String[] colsLS = {"Thời gian", "Loại GD", "Mã phiếu", "Số lượng", "Đơn giá", "Thành tiền", "Người thực hiện", "Ghi chú"};
        modelLichSu = new DefaultTableModel(colsLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLichSu = UI.table(modelLichSu);
        tblLichSu.setRowHeight(26);
        JScrollPane scrollLS = new JScrollPane(tblLichSu);
        lblSubHistory = new JLabel("Lịch sử nhập / xuất kho (Bấm vào 1 phụ tùng ở trên để xem)");
        lblSubHistory.setBorder(new EmptyBorder(4, 4, 4, 4));
        scrollLS.setBorder(new TitledBorder("Lịch sử giao dịch kho"));

        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setOpaque(false);
        pnlBottom.add(lblSubHistory, BorderLayout.NORTH);
        pnlBottom.add(scrollLS, BorderLayout.CENTER);

        splitPane.setTopComponent(scrollPT);
        splitPane.setBottomComponent(pnlBottom);
        content.add(splitPane, BorderLayout.CENTER);

        body.add(content, BorderLayout.CENTER);

        // Events
        btnTim.addActionListener(e -> loadData());
        txtSearch.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });
        tblPhuTung.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhuTung.getSelectedRow() != -1) {
                String maPT = modelPhuTung.getValueAt(tblPhuTung.convertRowIndexToModel(tblPhuTung.getSelectedRow()), 0).toString();
                loadHistory(maPT);
            }
        });
        btnThem.addActionListener(e -> showDialog(null));
        btnSua.addActionListener(e -> {
            int r = tblPhuTung.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phụ tùng để sửa!");
                return;
            }
            showDialog(tblPhuTung.convertRowIndexToModel(r));
        });
    }

    private void doiTrangThai(boolean xoa) {
        int selected = tblPhuTung.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phụ tùng.");
            return;
        }
        int row = tblPhuTung.convertRowIndexToModel(selected);
        String ma = modelPhuTung.getValueAt(row, 0).toString();
        boolean daNgung = chkDaNgung.isSelected();
        String action = xoa ? "Xóa vĩnh viễn" : btnTrangThai.getText();
        String question = action + " phụ tùng " + ma + " – " + modelPhuTung.getValueAt(row, 1) + "?";
        if (xoa) question += "\nPhụ tùng sẽ bị gỡ khỏi danh sách và không thể khôi phục.";
        Object[] options = {"Xác nhận", "Hủy"};
        if (JOptionPane.showOptionDialog(this, question, action, JOptionPane.YES_NO_OPTION,
                xoa ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE,
                null, options, options[1]) != 0) return;

        String sql = xoa ? "EXEC dbo.XoaPhuTungDaNgung ?"
                : "UPDATE dbo.PhuTung SET trangThaiKinhDoanh=? WHERE maPhuTung=? AND trangThaiKinhDoanh=?";
        try (Connection conn = ConnectDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (xoa) {
                ps.setString(1, ma);
                ps.execute();
            } else {
                ps.setInt(1, daNgung ? 0 : 1);
                ps.setString(2, ma);
                ps.setInt(3, daNgung ? 1 : 0);
                if (ps.executeUpdate() != 1) throw new SQLException("Phụ tùng đã thay đổi trạng thái.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), action, JOptionPane.ERROR_MESSAGE);
        }
        loadData();
    }

    private void loadData() {
        modelPhuTung.setRowCount(0);
        modelLichSu.setRowCount(0);
        String kw = "%" + txtSearch.getText().trim() + "%";
        lblSubHistory.setText("Chọn phụ tùng để xem lịch sử nhập / xuất kho.");
        String sql = "SELECT maPhuTung, tenPhuTung, loaiPhuTung, donViTinh, soLuongTon, tonKhoToiThieu, donGiaNhap, donGiaBan, viTriLuuKho "
                   + "FROM PhuTung WHERE (maPhuTung LIKE ? OR tenPhuTung LIKE ? OR loaiPhuTung LIKE ?) AND trangThaiKinhDoanh=? ORDER BY maPhuTung";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setInt(4, chkDaNgung.isSelected() ? 1 : 0);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int ton = rs.getInt("soLuongTon");
                    int cb = rs.getInt("tonKhoToiThieu");
                    String tt = (ton <= 0) ? "Hết hàng" : (ton <= cb ? "Sắp hết" : "Đủ hàng");

                    modelPhuTung.addRow(new Object[]{
                        rs.getString("maPhuTung"),
                        rs.getString("tenPhuTung"),
                        rs.getString("loaiPhuTung"),
                        rs.getString("donViTinh"),
                        ton,
                        cb,
                        dfMoney.format(rs.getDouble("donGiaNhap")),
                        dfMoney.format(rs.getDouble("donGiaBan")),
                        rs.getString("viTriLuuKho"),
                        chkDaNgung.isSelected() ? "Ngừng kinh doanh" : tt
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phụ tùng: " + e.getMessage());
        }
    }

    private void loadHistory(String maPT) {
        modelLichSu.setRowCount(0);
        lblSubHistory.setText("Lịch sử giao dịch của phụ tùng: " + maPT);

        String sql = """
                SELECT pn.ngayNhap AS thoiGian, N'Nhập kho' AS loaiGD, pn.maPhieuNhap AS maPhieu,
                       ct.soLuongNhap AS soLuong, ct.donGiaNhap AS donGia, ct.thanhTien,
                       nv.hoTen AS nguoiTH, CONCAT(N'NCC: ', ncc.tenNCC) AS ghiChu
                FROM ChiTietNhapKho ct JOIN PhieuNhapKho pn ON ct.maPhieuNhap = pn.maPhieuNhap
                JOIN NhanVien nv ON pn.maNVKho = nv.maNV JOIN NhaCungCap ncc ON pn.maNCC = ncc.maNCC
                WHERE ct.maPhuTung = ?
                UNION ALL
                SELECT px.ngayXuat, N'Xuất kho', px.maPhieuXK, -ct.soLuongXuat, ct.donGiaXuat,
                       ct.thanhTien, nv.hoTen, px.lyDoXuat
                FROM ChiTietXuatKho ct JOIN PhieuXuatKho px ON px.maPhieuXK = ct.maPhieuXK
                LEFT JOIN NhanVien nv ON px.maNVKho = nv.maNV
                WHERE ct.maPhuTung = ? AND px.trangThai = N'Đã xuất kho'
                ORDER BY thoiGian DESC, maPhieu DESC
                """;
        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPT);
            ps.setString(2, maPT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("thoiGian");
                    modelLichSu.addRow(new Object[]{
                        ts != null ? sdfDate.format(ts) : "",
                        rs.getString("loaiGD"),
                        rs.getString("maPhieu"),
                        String.format("%+d", rs.getInt("soLuong")),
                        dfMoney.format(rs.getDouble("donGia")),
                        dfMoney.format(rs.getDouble("thanhTien")),
                        rs.getString("nguoiTH"),
                        rs.getString("ghiChu")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lịch sử: " + e.getMessage());
        }
    }

    private void showDialog(Integer row) {
        boolean isNew = (row == null);
        String existingId = isNew ? null : modelPhuTung.getValueAt(row, 0).toString();
        JTextField txtTen = new JTextField(isNew ? "" : modelPhuTung.getValueAt(row, 1).toString(), 26);
        JTextField txtLoai = new JTextField(isNew ? "Động cơ" : String.valueOf(modelPhuTung.getValueAt(row, 2)));
        JTextField txtDVT = new JTextField(isNew ? "Cái" : modelPhuTung.getValueAt(row, 3).toString());
        JTextField txtCanhBao = new JTextField(isNew ? "5" : modelPhuTung.getValueAt(row, 5).toString());
        JTextField txtGiaNhap = new JTextField(isNew ? "0" : modelPhuTung.getValueAt(row, 6).toString().replaceAll("[^0-9]", ""));
        JTextField txtGiaBan = new JTextField(isNew ? "0" : modelPhuTung.getValueAt(row, 7).toString().replaceAll("[^0-9]", ""));
        JTextField txtViTri = new JTextField(isNew ? "Kệ A1" : java.util.Objects.toString(modelPhuTung.getValueAt(row, 8), ""));

        FormDialog.Form form = new FormDialog.Form()
                .add("Tên phụ tùng *", txtTen)
                .add("Loại phụ tùng *", txtLoai)
                .add("Đơn vị tính *", txtDVT)
                .add("Mức cảnh báo tồn *", txtCanhBao)
                .add("Đơn giá nhập (₫) *", txtGiaNhap)
                .add("Đơn giá bán (₫) *", txtGiaBan)
                .add("Vị trí lưu kho", txtViTri);
        if (isNew) form.note("Mã phụ tùng được cấp tự động khi bấm <b>Lưu</b>.");

        String title = isNew ? "Thêm phụ tùng" : "Cập nhật phụ tùng " + existingId;
        boolean saved = FormDialog.show(this, title, form, () -> {
            try {
                String ten = txtTen.getText().trim();
                String loai = txtLoai.getText().trim();
                String dvt = txtDVT.getText().trim();
                int cb = Integer.parseInt(txtCanhBao.getText().trim());
                String viTri = txtViTri.getText().trim();
                if (ten.isEmpty()) return "Vui lòng nhập tên phụ tùng.";
                if (loai.isEmpty()) return "Vui lòng nhập loại phụ tùng.";
                if (dvt.isEmpty()) return "Vui lòng nhập đơn vị tính.";
                if (cb < 0) return "Mức cảnh báo tồn phải là số nguyên không âm.";
                String giaNhap = txtGiaNhap.getText().trim();
                String giaBan = txtGiaBan.getText().trim();
                String moneyPattern = "(?:[0-9]+|[0-9]{1,3}(?:[.][0-9]{3})+|[0-9]{1,3}(?:,[0-9]{3})+)";
                if (!giaNhap.matches(moneyPattern) || !giaBan.matches(moneyPattern)) {
                    return "Đơn giá phải là số nguyên không âm, ví dụ 90000 hoặc 90.000.";
                }
                java.math.BigDecimal gNhap = new java.math.BigDecimal(giaNhap.replace(".", "").replace(",", ""));
                java.math.BigDecimal gBan = new java.math.BigDecimal(giaBan.replace(".", "").replace(",", ""));
                String sql = isNew
                    ? "INSERT INTO PhuTung(tenPhuTung, loaiPhuTung, donViTinh, donGiaNhap, donGiaBan, tonKhoToiThieu, viTriLuuKho, maPhuTung, soLuongTon, thoiGianBaoHanh) VALUES(?,?,?,?,?,?,?,?,0,6)"
                    : "UPDATE PhuTung SET tenPhuTung=?, loaiPhuTung=?, donViTinh=?, donGiaNhap=?, donGiaBan=?, tonKhoToiThieu=?, viTriLuuKho=? WHERE maPhuTung=? AND trangThaiKinhDoanh=0";

                String savedId = ConnectDB.inTransaction(conn -> {
                    String ma = isNew ? IdGenerator.next(conn, IdGenerator.Kind.PHU_TUNG) : existingId;
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, ten);
                        ps.setString(2, loai);
                        ps.setString(3, dvt);
                        ps.setBigDecimal(4, gNhap);
                        ps.setBigDecimal(5, gBan);
                        ps.setInt(6, cb);
                        ps.setString(7, viTri);
                        ps.setString(8, ma);
                        if (ps.executeUpdate() != 1) throw new SQLException("Phụ tùng đã thay đổi trạng thái.");
                    }
                    return ma;
                });
                JOptionPane.showMessageDialog(this, "Đã lưu phụ tùng " + savedId + ".");
                return null;
            } catch (NumberFormatException ex) {
                return "Mức cảnh báo tồn phải là số nguyên từ 0 đến 2147483647.";
            } catch (SQLException ex) {
                return "Lỗi lưu dữ liệu: " + ex.getMessage();
            }
        });
        if (saved) loadData();
    }
}
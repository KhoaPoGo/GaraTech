package gui.panel;

import bus.DieuPhoiService;
import bus.PhieuTiepNhanSuaChuaBus;
import dao.DieuPhoiDao.PhieuCard;
import dao.NhanVienDao;
import dao.NhanVienDao.KtvWithLoad;
import entity.ChiTietDichVu;
import entity.PhieuTiepNhanSuaChua;
import enums.TrangThaiPhieu;
import gui.component.BasePanel;
import gui.component.KtvCellSupport;
import gui.component.KtvCellSupport.KtvOption;
import gui.component.Msg;
import gui.component.StatusBadge;
import gui.component.Theme;
import gui.component.UI;
import util.Async;
import util.Fmt;
import util.RoundedPanel;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Màn theo dõi tiến độ & điều phối KTV theo từng hạng mục dịch vụ cho quản lý. */
public final class DieuPhoiPanel extends BasePanel {
    private final DieuPhoiService service=new DieuPhoiService();
    private final PhieuTiepNhanSuaChuaBus phieuBus = new PhieuTiepNhanSuaChuaBus();
    private final NhanVienDao nhanVienDao = new NhanVienDao();
    private final JPanel board=new JPanel(new GridLayout(1,DieuPhoiService.CAC_COT.length,12,0));
    private final JTextArea info=new JTextArea();
    private final JLabel heading=UI.h2("Chọn một phiếu để xem chi tiết");
    private final JButton btnRefresh = UI.secondaryButton("Làm mới");
    private final DefaultTableModel modelDichVu = new DefaultTableModel(
            new String[]{"STT", "Mã DV", "Tên dịch vụ", "KTV phụ trách", "Trạng thái", "SL"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            if (c != 3 || selectedStatus == null || selectedStatus.isLocked()) return false;
            return !"Hoàn tất".equals(String.valueOf(getValueAt(r, 4)));
        }
    };
    private final JTable tblDichVu = UI.table(modelDichVu);
    private List<KtvWithLoad> listKtv = new ArrayList<>();
    private List<PhieuCard> tickets=new ArrayList<>();
    private String selected;
    private TrangThaiPhieu selectedStatus;
    private boolean suppressTableEvents = false;

    public DieuPhoiPanel(){
        super("Điều hành gara","Tiến độ & Điều phối KTV","Theo dõi tiến độ và phân công kỹ thuật viên cho từng hạng mục sửa chữa.");
        actions.add(btnRefresh);
        board.setOpaque(false); board.setPreferredSize(new Dimension(1200,360));
        initEvents();
        board.setOpaque(false); board.setPreferredSize(new Dimension(1200,320));
        JPanel detail=new JPanel(new BorderLayout(0,10)); detail.setOpaque(false);
        detail.add(heading,BorderLayout.NORTH);
        info.setEditable(false); info.setLineWrap(true); info.setWrapStyleWord(true); info.setOpaque(false);
        info.setFont(Theme.font(Font.PLAIN,13)); info.setForeground(Theme.MUTED);
        RoundedPanel leftCard=new RoundedPanel(); leftCard.setLayout(new BorderLayout()); leftCard.setBorder(BorderFactory.createEmptyBorder(14,16,14,16)); leftCard.add(new JScrollPane(info),BorderLayout.CENTER);

        RoundedPanel rightCard=new RoundedPanel();
        rightCard.setLayout(new BorderLayout(0, 8));
        rightCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel assignTop = new JPanel(new BorderLayout(8, 2));
        assignTop.setOpaque(false);
        assignTop.add(UI.h2("Phân công KTV theo dịch vụ"), BorderLayout.WEST);
        assignTop.add(UI.label("Click cột 'KTV phụ trách' để gán hoặc đổi thợ",
                Font.ITALIC, 12, Theme.MUTED), BorderLayout.EAST);
        rightCard.add(assignTop, BorderLayout.NORTH);
        tblDichVu.setRowHeight(32);
        tblDichVu.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblDichVu.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblDichVu.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblDichVu.getColumnModel().getColumn(3).setPreferredWidth(180);
        tblDichVu.getColumnModel().getColumn(4).setPreferredWidth(100);
        tblDichVu.getColumnModel().getColumn(5).setPreferredWidth(40);
        tblDichVu.getColumnModel().getColumn(3).setCellRenderer(
                KtvCellSupport.createRenderer((t, r) -> modelDichVu.isCellEditable(r, 3)));
        tblDichVu.getColumnModel().getColumn(3).setCellEditor(
                KtvCellSupport.createEditor(() -> listKtv));
        JScrollPane spDv = new JScrollPane(tblDichVu);
        spDv.setPreferredSize(new Dimension(520, 175));
        rightCard.add(spDv, BorderLayout.CENTER);

        JPanel detailSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        detailSplit.setOpaque(false);
        detailSplit.setPreferredSize(new Dimension(1200, 240));
        detailSplit.add(leftCard);
        detailSplit.add(rightCard);

        detail.add(detailSplit,BorderLayout.CENTER);
        JPanel content=new JPanel(new BorderLayout(0,18)); content.setOpaque(false); content.add(board,BorderLayout.NORTH); content.add(detail,BorderLayout.CENTER); body.add(content,BorderLayout.NORTH);
    }
    @Override public void onShow(){reload();}
    private void reload(){loadTechnicians(); Async.run(this,service::phieuTrenBang,rows->{tickets=rows;buildBoard();showSelected();});}
    private void loadTechnicians() {
        try {
            listKtv = nhanVienDao.findKyThuatVienKemTai();
        } catch (Exception ex) {
            listKtv = new ArrayList<>();
        }
    }

    private KtvOption findKtvOption(entity.NhanVien nv) {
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
    private void buildBoard(){
        board.removeAll();
        for(TrangThaiPhieu status:DieuPhoiService.CAC_COT){
            List<PhieuCard> rows=tickets.stream().filter(p->p.trangThai()==status).toList();
            RoundedPanel col=new RoundedPanel(12,new Color(0xEBEEF4)); col.setLayout(new BorderLayout(0,8)); col.setBorder(BorderFactory.createEmptyBorder(12,10,12,10));
            JPanel head=new JPanel(new BorderLayout()); head.setOpaque(false); head.add(new StatusBadge(status.label()),BorderLayout.WEST); head.add(UI.label(""+rows.size(),Font.BOLD,13,Theme.MUTED),BorderLayout.EAST); col.add(head,BorderLayout.NORTH);
            JPanel list=new JPanel(); list.setOpaque(false); list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));
            if(rows.isEmpty())list.add(UI.muted("Không có phiếu"));
            for(PhieuCard p:rows){RoundedPanel item=new RoundedPanel(10,Color.WHITE);item.setLayout(new BoxLayout(item,BoxLayout.Y_AXIS));item.setBorder(BorderFactory.createEmptyBorder(9,10,9,10));item.add(UI.label(p.maPhieuSC(),Font.BOLD,12,Theme.TEXT));item.add(UI.muted(p.bienSo()+" · "+p.tenXe()));item.add(UI.muted(p.tenKhach()));item.add(UI.muted("KTV: "+(p.tenKTV()==null?"Chưa gán":p.tenKTV())));if(p.duKien()!=null)item.add(UI.muted("Hẹn trả: "+Fmt.dateTime(p.duKien())));item.setAlignmentX(Component.LEFT_ALIGNMENT);item.setMaximumSize(new Dimension(Integer.MAX_VALUE,item.getPreferredSize().height));item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));item.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){selected=p.maPhieuSC();showSelected();}});list.add(item);list.add(Box.createVerticalStrut(8));}
            col.add(new JScrollPane(list),BorderLayout.CENTER); board.add(col);
        }
        board.revalidate();board.repaint();
    }
    private void showSelected(){
        PhieuCard p=tickets.stream().filter(x->x.maPhieuSC().equals(selected)).findFirst().orElse(null);
        selectedStatus = p != null ? p.trangThai() : null;
        suppressTableEvents = true;
        try {
            modelDichVu.setRowCount(0);
            if(p==null){
                heading.setText("Chọn một phiếu để xem chi tiết");
                info.setText("Chọn một phiếu trên bảng Kanban để xem chi tiết và phân công KTV cho từng hạng mục dịch vụ.");
                return;
            }
            heading.setText("Phiếu "+p.maPhieuSC()+" · "+p.trangThai().label());
            StringBuilder sb = new StringBuilder();
            sb.append("Khách hàng: ").append(p.tenKhach())
                    .append("\nXe: ").append(p.bienSo()).append(" · ").append(p.tenXe())
                    .append("\nKTV chính / kiểm tra: ").append(p.tenKTV()==null?"Chưa gán":p.tenKTV())
                    .append("\nYêu cầu: ").append(p.yeuCau()==null?"":p.yeuCau())
                    .append("\nNgày bắt đầu: ").append(p.batDau()==null?"Chưa bắt đầu":Fmt.dateTime(p.batDau()))
                    .append("\nHẹn trả: ").append(p.duKien()==null?"Chưa có":Fmt.dateTime(p.duKien()))
                    .append("\nTiến độ dịch vụ: ").append(p.tienDo()).append("% (").append(p.hangMucXong()).append("/").append(p.tongHangMuc()).append(")");
            info.setText(sb.toString());

            try {
                PhieuTiepNhanSuaChua full = phieuBus.layThongTinPhieu(p.maPhieuSC());
                if (full != null && full.getChiTietDichVu() != null) {
                    int stt = 1;
                    for (ChiTietDichVu ct : full.getChiTietDichVu()) {
                        String maDV = ct.getDichVu() != null ? ct.getDichVu().getMaDichVu() : "";
                        String tenDV = ct.getDichVu() != null ? ct.getDichVu().getTenDichVu() : "";
                        modelDichVu.addRow(new Object[]{
                                stt++, maDV, tenDV, findKtvOption(ct.getNhanVienKyThuat()), ct.getTrangThaiHienThi(), ct.getSoLuong()
                        });
                    }
                }
            } catch (Exception ignored) { }
        } finally {
            suppressTableEvents = false;
        }
    }

    private void onInlineAssignServiceKtv(int row) {
        if (selected == null || row < 0 || row >= modelDichVu.getRowCount()) return;
        String maDV = String.valueOf(modelDichVu.getValueAt(row, 1));
        Object val = modelDichVu.getValueAt(row, 3);
        String maNVKtv = (val instanceof KtvOption opt) ? opt.maNV() : null;
        try {
            phieuBus.phanCongKtvChoDichVu(selected, maDV, maNVKtv);
            reload();
        } catch (Exception ex) {
            Msg.error(this, ex.getMessage());
            showSelected();
        }
    }

    // ======================================================================
    // XỬ LÝ SỰ KIỆN Ở CUỐI CÙNG THEO QUY TẮC BẮT BUỘC
    // ======================================================================
    private void initEvents() {
        btnRefresh.addActionListener(e -> reload());
        modelDichVu.addTableModelListener(e -> {
            if (!suppressTableEvents
                    && e.getType() == TableModelEvent.UPDATE
                    && e.getColumn() == 3
                    && e.getFirstRow() >= 0) {
                onInlineAssignServiceKtv(e.getFirstRow());
            }
        });
    }

}

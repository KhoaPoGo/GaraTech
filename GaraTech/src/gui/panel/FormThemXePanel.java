package gui.panel;

import bus.KhachHangXeBus;
import com.formdev.flatlaf.FlatClientProperties;
import entity.KhachHang;
import entity.Xe;
import gui.component.Msg;
import gui.component.Theme;
import gui.component.UI;
import util.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Form thêm xe cho khách hàng hiện có.
 */
public final class FormThemXePanel extends JPanel {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Consumer<Xe> onSaved;
    private final Runnable onCancel;

    private KhachHang currentCustomer;

    // Header banner labels
    private final JLabel lblAddVehCustName = UI.h2("Khách hàng");
    private final JLabel lblAddVehCustSub = UI.muted("Mã KH · SĐT");
    private final JLabel lblAddVehPlatesCompare = UI.muted("Biển số đã có để đối chiếu: ---");
    private final JLabel lblAddVehPointsStat = UI.h2("0");
    private final JLabel lblAddVehCountStat = UI.h2("0 xe");

    private static final String[] HANG_XE_LIST = {
            "Toyota", "Honda", "Hyundai", "Kia", "Mazda", "Ford",
            "Mitsubishi", "VinFast", "Suzuki", "Mercedes-Benz",
            "BMW", "Lexus", "Nissan", "Chevrolet", "Isuzu", "Peugeot", "Khác"
    };

    private static final String[] MAU_SON_LIST = {
            "Trắng", "Đen", "Bạc", "Xám", "Đỏ", "Xanh dương",
            "Xanh lá", "Nâu", "Vàng", "Cam", "Kem / Be", "Khác"
    };

    // Form inputs
    private final JTextField txtAddVehPlate = new JTextField();
    private final JComboBox<String> cboAddVehBrand = new JComboBox<>(HANG_XE_LIST);
    private final JTextField txtAddVehModel = new JTextField();
    private final JTextField txtAddVehYear = new JTextField();
    private final JComboBox<String> cboAddVehColor = new JComboBox<>(MAU_SON_LIST);
    private final JTextField txtAddVehOdo = new JTextField("0");
    private final JTextField txtAddVehRegDate = new JTextField();

    public FormThemXePanel(Consumer<Xe> onSaved, Runnable onCancel) {
        this.onSaved = Objects.requireNonNull(onSaved, "onSaved must not be null");
        this.onCancel = Objects.requireNonNull(onCancel, "onCancel must not be null");

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        buildUI();
    }

    private void buildUI() {
        // 1. Customer summary header banner card
        RoundedPanel banner = new RoundedPanel(14, Theme.CARD);
        banner.setLayout(new BorderLayout(20, 0));
        banner.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel bLeft = new JPanel();
        bLeft.setOpaque(false);
        bLeft.setLayout(new BoxLayout(bLeft, BoxLayout.Y_AXIS));
        bLeft.add(lblAddVehCustName);
        bLeft.add(Box.createVerticalStrut(4));
        bLeft.add(lblAddVehCustSub);
        bLeft.add(Box.createVerticalStrut(4));
        bLeft.add(lblAddVehPlatesCompare);
        banner.add(bLeft, BorderLayout.CENTER);

        JPanel bRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 0));
        bRight.setOpaque(false);

        JPanel statPoints = new JPanel(new BorderLayout(0, 2));
        statPoints.setOpaque(false);
        statPoints.add(lblAddVehPointsStat, BorderLayout.NORTH);
        statPoints.add(UI.muted("Điểm tích lũy"), BorderLayout.SOUTH);

        JPanel statCount = new JPanel(new BorderLayout(0, 2));
        statCount.setOpaque(false);
        statCount.add(lblAddVehCountStat, BorderLayout.NORTH);
        statCount.add(UI.muted("Đang thuộc khách hàng"), BorderLayout.SOUTH);

        bRight.add(statPoints);
        bRight.add(statCount);
        banner.add(bRight, BorderLayout.EAST);
        banner.setAlignmentX(LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        add(banner);

        add(Box.createVerticalStrut(16));

        // 2. Vehicle form card
        RoundedPanel card = new RoundedPanel(16, Theme.CARD);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        formHead.add(UI.h2("Thông tin phương tiện"), BorderLayout.WEST);
        formHead.add(UI.muted("* Thông tin bắt buộc"), BorderLayout.EAST);
        card.add(formHead, BorderLayout.NORTH);

        cboAddVehBrand.setEditable(true);
        cboAddVehColor.setEditable(true);

        JPanel grid = new JPanel(new GridLayout(4, 2, 20, 14));
        grid.setOpaque(false);

        grid.add(formFieldInput("Biển số *", txtAddVehPlate, "Chữ in hoa; 6~12 ký tự; không trùng xe đã có."));
        grid.add(formFieldCombo("Hãng xe *", cboAddVehBrand, "Chọn hãng xe phổ biến hoặc nhập trực tiếp"));

        grid.add(formFieldInput("Dòng xe (Model) *", txtAddVehModel, "Ví dụ: Vios, Seltos, City, Ranger..."));
        grid.add(formFieldInput("Năm sản xuất *", txtAddVehYear, "Từ 1980 đến năm hiện tại"));

        grid.add(formFieldCombo("Màu sơn *", cboAddVehColor, "Chọn màu sơn hoặc nhập trực tiếp"));
        grid.add(formFieldInput("ODO hiện tại *", txtAddVehOdo, "Số km không âm"));

        grid.add(formFieldInput("Ngày đăng ký *", txtAddVehRegDate, "Định dạng dd/MM/yyyy, không sau hôm nay"));
        JPanel emptyCell = new JPanel();
        emptyCell.setOpaque(false);
        grid.add(emptyCell);

        // Bottom Actions: Lưu xe | Hủy
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        bot.setOpaque(false);

        JButton btnSaveVeh = UI.primaryButton("Lưu xe");
        JButton btnCancelVeh = UI.secondaryButton("Hủy");

        btnSaveVeh.addActionListener(e -> handleSaveVehicle());
        btnCancelVeh.addActionListener(e -> onCancel.run());

        bot.add(btnSaveVeh);
        bot.add(btnCancelVeh);
        bot.setAlignmentX(LEFT_ALIGNMENT);

        JPanel vContent = new JPanel();
        vContent.setOpaque(false);
        vContent.setLayout(new BoxLayout(vContent, BoxLayout.Y_AXIS));
        vContent.add(grid);
        vContent.add(Box.createVerticalStrut(20));
        vContent.add(bot);

        card.add(vContent, BorderLayout.CENTER);
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));
        add(card);
        add(Box.createVerticalGlue());
    }

    public void setCustomer(KhachHang kh, String pendingPlate) {
        this.currentCustomer = kh;
        if (kh == null) return;

        lblAddVehCustName.setText(kh.getHoTen());
        lblAddVehCustSub.setText(kh.getMaKH() + " · SĐT: " + kh.getSoDienThoai());

        List<Xe> existingVehicles = KhachHangXeBus.getDanhSachXe(kh.getMaKH());
        StringBuilder sbPlates = new StringBuilder("Biển số đã có để đối chiếu: ");
        if (existingVehicles.isEmpty()) {
            sbPlates.append("Chưa có xe nào");
        } else {
            for (int i = 0; i < existingVehicles.size(); i++) {
                sbPlates.append(existingVehicles.get(i).getBienSo());
                if (i < existingVehicles.size() - 1) sbPlates.append(" · ");
            }
        }
        lblAddVehPlatesCompare.setText(sbPlates.toString());

        lblAddVehPointsStat.setText(String.valueOf(kh.getDiemTichLuy()));
        lblAddVehCountStat.setText(existingVehicles.size() + " xe");

        // Clear & populate inputs
        txtAddVehPlate.setText(pendingPlate != null ? pendingPlate : "");
        cboAddVehBrand.setSelectedIndex(0);
        txtAddVehModel.setText("");
        txtAddVehYear.setText(String.valueOf(LocalDate.now().getYear()));
        cboAddVehColor.setSelectedIndex(0);
        txtAddVehOdo.setText("0");
        txtAddVehRegDate.setText(LocalDate.now().format(DMY));

        txtAddVehPlate.requestFocusInWindow();
    }

    private void handleSaveVehicle() {
        if (currentCustomer == null) return;
        try {
            String plate = txtAddVehPlate.getText().trim().toUpperCase();
            Object brandObj = cboAddVehBrand.getEditor().getItem();
            String hangXe = brandObj != null ? brandObj.toString().trim() : "";
            String model = txtAddVehModel.getText().trim();

            int year = Integer.parseInt(txtAddVehYear.getText().trim());
            Object colorObj = cboAddVehColor.getEditor().getItem();
            String color = colorObj != null ? colorObj.toString().trim() : "";
            float odo = Float.parseFloat(txtAddVehOdo.getText().trim().replaceAll("[^0-9.]", ""));
            String engine = "";
            LocalDateTime regDate = LocalDate.parse(txtAddVehRegDate.getText().trim(), DMY).atStartOfDay();

            Xe newXe = new Xe(plate, currentCustomer, hangXe, model, year, color, engine, odo, regDate);
            KhachHangXeBus.themXeChoKhachHang(newXe);

            Msg.info(this, "Đã thêm phương tiện " + plate + " cho khách hàng " + currentCustomer.getHoTen() + "!");
            onSaved.accept(newXe);
        } catch (IllegalArgumentException ex) {
            Msg.error(this, ex.getMessage());
        } catch (Exception ex) {
            Msg.error(this, "Lỗi khi lưu phương tiện: " + ex.getMessage());
        }
    }

    private JPanel formFieldCombo(String label, JComboBox<String> cbo, String hint) {
        styleCombo(cbo);
        return wrapFieldBox(label, cbo, hint);
    }

    private JPanel formFieldInput(String label, JTextField tf, String hint) {
        styleInput(tf, null);
        return wrapFieldBox(label, tf, hint);
    }

    private JPanel wrapFieldBox(String label, JComponent field, String hint) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.TEXT);
        l.setPreferredSize(new Dimension(200, 20));
        l.setMinimumSize(new Dimension(50, 20));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(6));

        field.setAlignmentX(LEFT_ALIGNMENT);
        p.add(field);

        p.add(Box.createVerticalStrut(4));
        JLabel h = new JLabel(hint != null && !hint.isEmpty() ? hint : " ");
        h.setFont(Theme.font(Font.PLAIN, 11));
        h.setForeground(hint != null && !hint.isEmpty() ? Theme.MUTED : new Color(0, 0, 0, 0));
        h.setPreferredSize(new Dimension(200, 16));
        h.setMinimumSize(new Dimension(50, 16));
        h.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        h.setAlignmentX(LEFT_ALIGNMENT);
        p.add(h);

        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private void styleCombo(JComboBox<String> cbo) {
        cbo.setFont(Theme.font(Font.PLAIN, 13));
        cbo.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderColor:#D5DBE5");
        cbo.setPreferredSize(new Dimension(200, 38));
        cbo.setMinimumSize(new Dimension(50, 38));
        cbo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private void styleInput(JTextField tf, String placeholder) {
        tf.setFont(Theme.font(Font.PLAIN, 13));
        tf.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:6,10,6,10; borderColor:#D5DBE5");
        tf.setPreferredSize(new Dimension(200, 38));
        tf.setMinimumSize(new Dimension(50, 38));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        if (placeholder != null) {
            tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
    }
}

package gui;

import com.formdev.flatlaf.FlatClientProperties;
import connectDB.ConnectDB;
import connectDB.StartupCheck;
import gui.component.Theme;
import gui.component.UI;
import util.Images;
import util.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Màn hình chờ lúc khởi động: hiện logo + thanh tiến độ trong lúc đọc cấu hình, kết nối SQL Server và kiểm tra CSDL,
 * xong thì mở màn hình đăng nhập. Nếu có lỗi (không kết nối được, thiếu bảng) thì báo ngay trên màn hình chờ
 * kèm hướng dẫn và nút Thử lại / Thoát (hoặc Vẫn mở khi chỉ thiếu bảng).
 *
 * <pre>
 * SwingUtilities.invokeLater(() -> SplashScreen.run(Main::showLogin));
 * </pre>
 * Màn hình chờ luôn hiện tối thiểu {@value #TOI_THIEU_MS} ms để không chớp nháy khi máy khởi động quá nhanh.
 */
public final class SplashScreen extends JWindow {
    static final String PHIEN_BAN = "1.0";
    static final int RONG = 560, CAO = 450;
    static final int TOI_THIEU_MS = 1500;

    private final Flow flow;

    private SplashScreen(Runnable khiSanSang) {
        Content content = new Content();
        setAlwaysOnTop(true);
        setContentPane(content);
        setSize(RONG, CAO);
        setLocationRelativeTo(null);
        try {
            setShape(new RoundRectangle2D.Float(0, 0, RONG, CAO, 28, 28));   // bo góc (bỏ qua nếu hệ điều hành không hỗ trợ)
        } catch (RuntimeException ignored) { }
        flow = new Flow(content, ConnectDB.demoMode(), TOI_THIEU_MS, StartupCheck::kiemTra, khiSanSang, this::dongMem, () -> System.exit(0));
    }

    /** Hiện màn hình chờ rồi chạy {@code khiSanSang} (thường là mở màn hình đăng nhập) trên luồng giao diện. */
    public static void run(Runnable khiSanSang) {
        SplashScreen s = new SplashScreen(khiSanSang);
        s.setVisible(true);
        s.flow.khoiDong();
    }

    /** Mờ dần rồi đóng (nếu hệ điều hành không hỗ trợ độ trong suốt thì đóng ngay). */
    private void dongMem() {
        float[] opacity = {1f};
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            opacity[0] -= 0.14f;
            try {
                if (opacity[0] <= 0f) {
                    t.stop();
                    dispose();
                } else {
                    setOpacity(opacity[0]);
                }
            } catch (RuntimeException ex) {
                t.stop();
                dispose();
            }
        });
        t.start();
    }

    // ===================================================================================== luồng điều khiển

    /**
     * Điều khiển các bước khởi động (tách khỏi cửa sổ để kiểm thử được mà không cần màn hình).
     * Mọi hàm gọi lại đều chạy trên luồng giao diện.
     */
    static final class Flow {
        private record Buoc(int phanTram, String noiDung) {}

        private final Content view;
        private final boolean demo;
        private final int toiThieuMs;
        private final Function<BiConsumer<Integer, String>, StartupCheck.Result> kiemTra;
        private final Runnable khiSanSang, dong, thoat;

        Flow(Content view, boolean demo, int toiThieuMs,
             Function<BiConsumer<Integer, String>, StartupCheck.Result> kiemTra,
             Runnable khiSanSang, Runnable dong, Runnable thoat) {
            this.view = view;
            this.demo = demo;
            this.toiThieuMs = toiThieuMs;
            this.kiemTra = kiemTra;
            this.khiSanSang = khiSanSang;
            this.dong = dong;
            this.thoat = thoat;
            view.btnThuLai.addActionListener(e -> khoiDong());
            view.btnVanMo.addActionListener(e -> moUngDung());
            view.btnThoat.addActionListener(e -> thoat.run());
        }

        void khoiDong() {
            long batDau = System.currentTimeMillis();
            view.xoaThongBao();
            view.datTienDo(10, "Đang khởi tạo giao diện…");
            new SwingWorker<StartupCheck.Result, Buoc>() {
                @Override protected StartupCheck.Result doInBackground() {
                    return kiemTra.apply((pt, nd) -> publish(new Buoc(pt, nd)));
                }

                @Override protected void process(java.util.List<Buoc> chunks) {
                    Buoc b = chunks.get(chunks.size() - 1);
                    view.datTienDo(b.phanTram(), b.noiDung());
                }

                @Override protected void done() {
                    StartupCheck.Result r;
                    try {
                        r = get();
                    } catch (Exception e) {
                        r = new StartupCheck.Result(StartupCheck.Ket.KHONG_KET_NOI, "Lỗi khi khởi động: " + e.getMessage());
                    }
                    StartupCheck.Result kq = r;
                    long conLai = toiThieuMs - (System.currentTimeMillis() - batDau);
                    sauMoi(Math.max(0, (int) conLai), () -> ketThuc(kq));
                }
            }.execute();
        }

        private void ketThuc(StartupCheck.Result r) {
            if (r.ok()) {
                view.datTienDo(100, "Sẵn sàng");
                sauMoi(300, this::moUngDung);
            } else if (demo) {
                view.baoCanhBao(r.thongBao() + " Đang chạy ở chế độ demo.");
                sauMoi(2200, this::moUngDung);
            } else {
                view.baoLoi(r.thongBao(), r.ket() == StartupCheck.Ket.THIEU_BANG);
            }
        }

        private void moUngDung() {
            khiSanSang.run();
            dong.run();
        }

        private static void sauMoi(int ms, Runnable r) {
            Timer t = new Timer(Math.max(1, ms), e -> r.run());
            t.setRepeats(false);
            t.start();
        }
    }

    // ===================================================================================== giao diện

    /** Nội dung màn hình chờ (tách riêng để dựng ảnh kiểm tra giao diện không cần cửa sổ thật). */
    static final class Content extends JPanel {
        private static final Color CHU_PHU = new Color(0x9FB0C8);
        private static final Color CHU_TRANG_THAI = new Color(0xC9D4E5);

        final JProgressBar bar = new JProgressBar(0, 1000);
        private final JPanel khungTrangThai = new JPanel();
        private String noiDungHienTai = "";
        final JPanel hanhDong = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        final JButton btnThuLai = UI.primaryButton("Thử lại");
        final JButton btnVanMo = UI.secondaryButton("Vẫn mở ứng dụng");
        final JButton btnThoat = UI.secondaryButton("Thoát");

        private double hienTai = 0;      // vị trí đang vẽ (0..1000) đuổi theo mục tiêu để thanh chạy mượt
        private int mucTieu = 0;
        private final Timer anim = new Timer(16, e -> buoc());

        Content() {
            super(new BorderLayout(0, 18));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(32, 48, 20, 48));

            ImageIcon logo = Images.icon("logo.png", 168, 128);
            JLabel lbLogo = new JLabel(logo);
            RoundedPanel the = new RoundedPanel(22, Color.WHITE);
            the.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 14));
            the.add(lbLogo);
            the.setMaximumSize(new Dimension(240, 190));
            the.setPreferredSize(new Dimension(240, logo == null ? 120 : logo.getIconHeight() + 28));

            JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoRow.setOpaque(false);
            logoRow.add(the);

            JLabel tieuDe = UI.label("Hệ thống quản lý gara ô tô", Font.BOLD, 18, Color.WHITE);
            tieuDe.setHorizontalAlignment(SwingConstants.CENTER);
            tieuDe.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel phu = UI.label("Đang khởi động, vui lòng chờ trong giây lát…", Font.PLAIN, 12, CHU_PHU);
            phu.setAlignmentX(Component.CENTER_ALIGNMENT);
            JPanel dau = new JPanel();
            dau.setOpaque(false);
            dau.setLayout(new BoxLayout(dau, BoxLayout.Y_AXIS));
            dau.add(logoRow);
            dau.add(Box.createVerticalStrut(16));
            dau.add(tieuDe);
            dau.add(Box.createVerticalStrut(4));
            dau.add(phu);

            bar.putClientProperty(FlatClientProperties.STYLE,
                    "arc:999; foreground:#FBC52D; background:#1B3358; border:0,0,0,0");
            bar.setPreferredSize(new Dimension(10, 6));
            khungTrangThai.setOpaque(false);
            khungTrangThai.setLayout(new BoxLayout(khungTrangThai, BoxLayout.Y_AXIS));
            khungTrangThai.setAlignmentX(Component.CENTER_ALIGNMENT);
            datChu(" ", CHU_TRANG_THAI);

            hanhDong.setOpaque(false);
            hanhDong.add(btnThuLai);
            hanhDong.add(btnVanMo);
            hanhDong.add(btnThoat);
            hanhDong.setVisible(false);

            JLabel chan = UI.label("GaraTech · Phiên bản " + PHIEN_BAN, Font.PLAIN, 11, new Color(0x6F819E));
            chan.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel duoi = new JPanel();
            duoi.setOpaque(false);
            duoi.setLayout(new BoxLayout(duoi, BoxLayout.Y_AXIS));
            duoi.add(bar);
            duoi.add(Box.createVerticalStrut(10));
            duoi.add(khungTrangThai);
            duoi.add(Box.createVerticalStrut(10));
            duoi.add(hanhDong);
            duoi.add(Box.createVerticalStrut(8));
            duoi.add(chan);

            add(dau, BorderLayout.NORTH);
            add(duoi, BorderLayout.SOUTH);
        }

        @Override
        public void addNotify() {
            super.addNotify();
            anim.start();
        }

        @Override
        public void removeNotify() {
            anim.stop();
            super.removeNotify();
        }

        private void buoc() {
            if (Math.abs(mucTieu - hienTai) < 0.5) { hienTai = mucTieu; }
            else { hienTai += (mucTieu - hienTai) * 0.16 + Math.signum(mucTieu - hienTai) * 0.4; }
            bar.setValue((int) Math.round(hienTai));
        }

        /** Đặt mục tiêu tiến độ (0–100%) và dòng trạng thái; thanh chạy mượt tới mục tiêu. */
        void datTienDo(int phanTram, String noiDung) {
            mucTieu = Math.max(mucTieu, Math.min(100, phanTram) * 10);
            datChu(noiDung, CHU_TRANG_THAI);
        }

        /** Đặt tiến độ ngay lập tức, không hoạt ảnh (dùng khi kiểm thử giao diện). */
        void datTienDoNgay(int phanTram, String noiDung) {
            mucTieu = phanTram * 10;
            hienTai = mucTieu;
            bar.setValue(mucTieu);
            datChu(noiDung, CHU_TRANG_THAI);
        }

        void xoaThongBao() {
            hanhDong.setVisible(false);
            mucTieu = 0;
            hienTai = 0;
            bar.setValue(0);
            bar.putClientProperty(FlatClientProperties.STYLE, "arc:999; foreground:#FBC52D; background:#1B3358; border:0,0,0,0");
            datChu(" ", CHU_TRANG_THAI);
            revalidate();
        }

        void baoCanhBao(String noiDung) {
            datChu(noiDung, Theme.YELLOW);
        }

        /** Báo lỗi chặn khởi động: thanh chuyển đỏ, hiện nút Thử lại / Thoát (+ Vẫn mở nếu choPhepMo). */
        void baoLoi(String noiDung, boolean choPhepMo) {
            bar.putClientProperty(FlatClientProperties.STYLE, "arc:999; foreground:#E5584D; background:#1B3358; border:0,0,0,0");
            datChu(noiDung, new Color(0xFFB4AB));
            btnVanMo.setVisible(choPhepMo);
            hanhDong.setVisible(true);
            revalidate();
            repaint();
        }

        /** Nội dung dòng trạng thái đang hiển thị (các dòng cách nhau bằng xuống dòng). */
        String noiDung() { return noiDungHienTai; }

        /**
         * Hiện chữ trạng thái, tự ngắt dòng theo độ rộng thật của font (mỗi dòng một JLabel thường, không dùng HTML
         * vì HTML đo chữ lệch font nên có thể bị cắt mép).
         */
        private void datChu(String text, Color mau) {
            java.util.List<String> dong = ngatDong(text, 430);
            noiDungHienTai = String.join("\n", dong);
            khungTrangThai.removeAll();
            for (String d : dong) {
                JLabel l = UI.label(d, Font.PLAIN, 12, mau);
                l.setAlignmentX(Component.CENTER_ALIGNMENT);
                khungTrangThai.add(l);
            }
            khungTrangThai.revalidate();
            khungTrangThai.repaint();
        }

        private java.util.List<String> ngatDong(String text, int toiDa) {
            java.awt.FontMetrics fm = getFontMetrics(Theme.font(Font.PLAIN, 12));
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String w : text.trim().split("\\s+")) {
                String thu = cur.length() == 0 ? w : cur + " " + w;
                if (cur.length() > 0 && fm.stringWidth(thu) > toiDa) {
                    out.add(cur.toString());
                    cur = new StringBuilder(w);
                } else {
                    cur = new StringBuilder(thu);
                }
            }
            out.add(cur.toString());
            return out;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.NAVY);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
            g2.setColor(Theme.NAVY_LIGHT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

package gui.component;

import gui.Screen;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;

/**
 * Lớp cha của MỌI màn hình. Cung cấp sẵn tiêu đề trang (eyebrow + title + subtitle), vùng nút hành động
 * bên phải ({@link #actions}) và vùng nội dung ({@link #body}, layout mặc định BorderLayout).
 *
 * Cách làm một màn hình mới:
 * <pre>
 * public class KhachHangXePanel extends BasePanel {
 *     public KhachHangXePanel() {
 *         super("LỄ TÂN", "Khách hàng & xe", "Tra cứu khách hàng, phương tiện và lịch sử sửa chữa.");
 *         actions.add(UI.primaryButton("+ Thêm khách hàng"));
 *         body.add(buildContent(), BorderLayout.NORTH);
 *     }
 *     {@literal @}Override public void onShow() { reloadFromDb(); }   // gọi mỗi lần mở màn hình
 * }
 * </pre>
 * Rồi đăng ký trong {@code Screen} (chỉ thêm tham chiếu constructor).
 */
public abstract class BasePanel extends JPanel implements Scrollable {
    /** Nút ở góc phải của tiêu đề trang. */
    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    /** Nội dung chính của màn hình. */
    protected final JPanel body = new JPanel(new BorderLayout());

    protected final JLabel lblEyebrow;
    protected final JLabel lblTitle;
    protected final JLabel lblSubtitle;
    private final Component strutTop;
    private final Component strutBottom;

    protected BasePanel(String eyebrow, String title, String subtitle) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(18, 28, 24, 28));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        lblEyebrow = UI.eyebrow("");
        lblEyebrow.setVisible(false);

        lblTitle = UI.label(title != null ? title : "", Font.BOLD, 20, Theme.TEXT);

        lblSubtitle = UI.muted("");
        lblSubtitle.setVisible(false);

        strutTop = Box.createVerticalStrut(4);
        strutTop.setVisible(false);
        strutBottom = Box.createVerticalStrut(4);
        strutBottom.setVisible(false);

        for (JComponent c : new JComponent[]{lblEyebrow, lblTitle, lblSubtitle}) c.setAlignmentX(LEFT_ALIGNMENT);
        text.add(lblEyebrow);
        text.add(strutTop);
        text.add(lblTitle);
        text.add(strutBottom);
        text.add(lblSubtitle);

        actions.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(text, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);

        body.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public void setHeader(String eyebrow, String title, String subtitle) {
        lblEyebrow.setVisible(false);
        if (strutTop != null) strutTop.setVisible(false);
        if (title != null) {
            lblTitle.setText(title);
        }
        lblSubtitle.setVisible(false);
        if (strutBottom != null) strutBottom.setVisible(false);
    }

    /** Được gọi mỗi lần người dùng mở màn hình này: nạp lại dữ liệu từ CSDL ở đây. */
    public void onShow() { }

    // ---- Scrollable: làm panel co giãn theo bề ngang cửa sổ, chỉ cuộn dọc ----
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}

package main;

import gui.LoginFrame;
import gui.SplashScreen;
import gui.component.Theme;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        Theme.install();
        // Màn hình chờ: kiểm tra kết nối CSDL rồi mở màn hình đăng nhập
        SwingUtilities.invokeLater(() -> SplashScreen.run(Main::showLogin));
    }

    /** Mở màn hình đăng nhập (dùng cả khi khởi động xong lẫn khi người dùng đăng xuất). */
    public static void showLogin() {
        new LoginFrame().setVisible(true);
    }
}
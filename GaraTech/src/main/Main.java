package main;

import gui.LoginFrame;
import gui.component.Theme;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        Theme.install();
        SwingUtilities.invokeLater(Main::showLogin);
    }

    public static void showLogin() {
        new LoginFrame().setVisible(true);
    }
}
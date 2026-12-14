package gym;

import gym.controller.GymController;
import gym.dao.*;
import gym.model.GymException;
import gym.view.*;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class Main {
    private final JFrame window = new JFrame("GymPro  •  Student Edition");
    private final GymController controller;
    private final boolean demo;

    private Main(Database db, boolean demo) {
        this.demo = demo;
        controller = new GymController(db);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setMinimumSize(new Dimension(960, 610));
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        window.setSize(Math.min(1270, bounds.width), Math.min(820, bounds.height));
        window.setLocationRelativeTo(null);
        login();
        window.setVisible(true);
    }

    private void login() {
        controller.logout();
        window.setContentPane(new LoginPanel(controller, demo, () -> {
            window.setContentPane(new MainPanel(controller, demo, this::login));
            window.revalidate();
            window.repaint();
        }));
        window.revalidate();
        window.repaint();
    }

    public static void main(String[] args) {
        boolean demo = !Arrays.asList(args).contains("--mysql");
        boolean check = Arrays.asList(args).contains("--check");
        try {
            Database db = Database.open(!demo);
            SampleData.initialize(db, demo);
            if (check) {
                System.out.println((demo ? "H2" : "MySQL") + " OK | members = " + new MemberDao(db).all().size());
                db.close();
                return;
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { db.close(); } catch (Exception e) { e.printStackTrace(); }
            }));
            SwingUtilities.invokeLater(() -> {
                Ui.theme(false);
                new Main(db, demo);
            });
        } catch (Exception e) {
            e.printStackTrace();
            String message = e instanceof GymException ? e.getMessage() : demo
                    ? "Không mở được dữ liệu. Hãy đóng bản GymPro khác và kiểm tra quyền ghi thư mục data."
                    : "Kiểm tra MySQL, tên database, tài khoản và mật khẩu. Xem README.md.";
            if (!check) JOptionPane.showMessageDialog(null, message, "GymPro", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}

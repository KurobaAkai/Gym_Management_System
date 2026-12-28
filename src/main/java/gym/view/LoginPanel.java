package gym.view;

import gym.controller.GymController;
import javax.swing.*;
import java.awt.*;
import static gym.view.Ui.*;

public class LoginPanel extends JPanel {
    public LoginPanel(GymController controller, boolean demo, Runnable success) {
        super(new GridLayout(1, 2));
        add(new Cover());
        JPanel right = new JPanel(new GridBagLayout());
        JPanel form = panel(null);
        form.setPreferredSize(new Dimension(360, 485));
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        pass.putClientProperty("JPasswordField.showRevealButton", true);
        user.putClientProperty("JTextField.placeholderText", "Nhập tên tài khoản");
        pass.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu");
        JButton login = primary("Đăng nhập", () -> {
            controller.login(user.getText(), new String(pass.getPassword()));
            success.run();
        });
        user.addActionListener(e -> pass.requestFocusInWindow());
        pass.addActionListener(e -> login.doClick());
        put(form, label("Đăng nhập", 32, INK, true), 0, 48);
        put(form, note("Chào mừng bạn trở lại hệ thống GymPro."), 52, 24);
        put(form, label("Tên đăng nhập", 14, INK, true), 104, 24);
        put(form, user, 132, 44);
        put(form, label("Mật khẩu", 14, INK, true), 190, 24);
        put(form, pass, 218, 44);
        put(form, login, 286, 46);
        if (demo) {
            put(form, note("Điền nhanh tài khoản demo"), 356, 22);
            JButton admin = button("Quản trị viên", () -> { user.setText("admin"); pass.setText("admin12345"); });
            JButton staff = button("Nhân viên", () -> { user.setText("staff"); pass.setText("staff12345"); });
            JPanel options = panel(new GridLayout(2, 2, 10, 6));
            options.add(admin);
            options.add(staff);
            options.add(button("Huấn luyện viên", () -> { user.setText("trainer"); pass.setText("trainer12345"); }));
            options.add(button("Hội viên", () -> { user.setText("customer"); pass.setText("customer12345"); }));
            put(form, options, 386, 86);
        } else put(form, note("MySQL   •   Tài khoản do phòng tập cấp"), 352, 30);
        right.add(form);
        add(right);
    }

    private void put(JPanel parent, Component item, int y, int h) {
        item.setBounds(0, y, 360, h);
        parent.add(item);
    }

    private static class Cover extends JPanel {
        private static final Image PHOTO =
                new ImageIcon(Cover.class.getResource("/images/gym.png")).getImage();

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D b = smooth(g);
            int w = getWidth(), h = getHeight();

            // Phủ kín khung, giữ tỷ lệ ảnh và cắt đều phần dư ở hai bên hoặc trên dưới.
            double scale = Math.max((double) w / PHOTO.getWidth(null), (double) h / PHOTO.getHeight(null));
            int width = (int) Math.ceil(PHOTO.getWidth(null) * scale);
            int height = (int) Math.ceil(PHOTO.getHeight(null) * scale);
            b.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            b.drawImage(PHOTO, (w - width) / 2, (h - height) / 2, width, height, this);

            b.setColor(BLUE);
            b.fillRoundRect(48, 44, 44, 44, 15, 15);
            new Symbol(2, Color.WHITE).paintIcon(this, b, 59, 55);
            b.setColor(Color.WHITE);
            b.setFont(font(27, true));
            b.drawString("GymPro", 104, 75);

            b.setFont(font(32, true));
            b.drawString("Quản lý phòng tập", 48, h - 130);
            b.drawString("trong tầm tay.", 48, h - 88);
            b.setFont(font(14, false));
            b.setColor(new Color(0xB4CEFF));
            b.drawString("GYMPRO    /    STUDENT EDITION", 50, h - 44);
            b.dispose();
        }
    }
}

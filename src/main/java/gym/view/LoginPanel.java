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

    // Vẽ đĩa tạ theo tỷ lệ của nửa trái cửa sổ.
    private static class Cover extends JPanel {
        protected void paintComponent(Graphics g) {
            Graphics2D b = smooth(g);
            int w = getWidth(), h = getHeight();
            b.setPaint(new GradientPaint(0, 0, NAVY, w, h, new Color(0x142F79)));
            b.fillRect(0, 0, w, h);
            b.setColor(new Color(255,255,255,24));
            for (int i = -h; i < w; i += 32) b.drawLine(i, h, i + h, 0);
            b.setColor(BLUE);
            b.fillRoundRect(48, 44, 44, 44, 15, 15);
            new Symbol(2, Color.WHITE).paintIcon(this, b, 59, 55);
            b.setColor(Color.WHITE);
            b.setFont(font(27, true));
            b.drawString("GymPro", 104, 75);

            Graphics2D plate = (Graphics2D)b.create();
            plate.translate(w * 0.56, h * 0.43);
            double scale = Math.min(w / 530.0, h / 720.0);
            plate.scale(scale, scale);
            plate.rotate(-0.35);
            plate.scale(0.83, 1);
            for (int dx = 60; dx >= 0; dx -= 2) {
                plate.setPaint(new GradientPaint(0,-155,new Color(0x568FFF),0,90,new Color(0x03184B)));
                plate.fillOval(-155 + dx, -155, 310, 310);
                if (dx % 14 == 0) {
                    plate.setColor(new Color(0x0A2984));
                    plate.drawOval(-155 + dx, -155, 310, 310);
                }
            }
            plate.setPaint(new GradientPaint(-130,-120,new Color(0x72D5FF),110,100,new Color(0x1842DD)));
            plate.fillOval(-155,-155,310,310);
            plate.setStroke(new BasicStroke(5));
            for (int r : new int[]{143, 130, 68}) {
                plate.setColor(new Color(255,255,255,108));
                plate.drawOval(-r, -r, 2*r, 2*r);
                plate.setColor(new Color(18,45,165,130));
                plate.drawOval(-r+2, -r+3, 2*r, 2*r);
            }
            plate.setColor(new Color(0xD9EDFF));
            plate.fillOval(-48,-48,96,96);
            plate.setColor(NAVY);
            plate.fillOval(-34,-34,68,68);
            plate.setColor(Color.WHITE);
            plate.setFont(font(24, true));
            plate.drawString("20 KG", -36, -89);
            plate.drawString("GYMPRO", -51, 103);
            plate.dispose();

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

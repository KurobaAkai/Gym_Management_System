package gym.view;

import gym.controller.GymController;
import javax.swing.*;
import java.awt.*;
import static gym.view.Ui.*;

public class LoginPanel extends JPanel {
    private final JPanel right = new JPanel(new GridBagLayout());
    private final JPanel form = panel(null);
    private final JTextField user = new JTextField();
    private final JPasswordField pass = new JPasswordField();
    private final JLabel greeting = note("Chào mừng bạn trở lại hệ thống GymPro.");

    public LoginPanel(GymController controller, boolean demo, Runnable success) {
        super(new GridLayout(1, 2));
        add(new Cover());
        form.setPreferredSize(new Dimension(360, demo ? 514 : 380));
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
        put(form, greeting, 52, 24);
        put(form, label("Tên đăng nhập", 14, INK, true), 104, 24);
        put(form, user, 132, 44);
        put(form, label("Mật khẩu", 14, INK, true), 190, 24);
        put(form, pass, 218, 44);
        put(form, login, 286, 46);
        put(form, link("Chưa có tài khoản? Đăng ký ngay", () -> registration(controller)), 338, 38);
        if (demo) {
            put(form, note("Điền nhanh tài khoản demo"), 392, 22);
            JButton admin = button("Quản trị viên", () -> { user.setText("admin"); pass.setText("admin12345"); });
            JButton staff = button("Nhân viên", () -> { user.setText("staff"); pass.setText("staff12345"); });
            JPanel options = panel(new GridLayout(2, 2, 10, 6));
            options.add(admin);
            options.add(staff);
            options.add(button("Huấn luyện viên", () -> { user.setText("trainer"); pass.setText("trainer12345"); }));
            options.add(button("Hội viên", () -> { user.setText("customer"); pass.setText("customer12345"); }));
            put(form, options, 422, 86);
        }
        right.add(form);
        add(right);
    }

    private JButton link(String text, Task task) {
        JButton button = button(text, task);
        button.putClientProperty("JButton.buttonType", "borderless");
        button.setForeground(ACCENT);
        button.setFont(font(14, true));
        return button;
    }

    private void showForm(JPanel page, JTextField focus) {
        right.removeAll();
        right.add(page);
        right.revalidate();
        right.repaint();
        focus.requestFocusInWindow();
    }

    private void registration(GymController controller) {
        pass.setText("");
        JPanel page = panel(null);
        page.setPreferredSize(new Dimension(360, 534));
        put(page, label("Đăng ký hội viên", 30, INK, true), 0, 44);
        put(page, note("Đã có hồ sơ tại quầy? Hãy liên hệ quản trị viên."), 46, 24);
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        phone.putClientProperty("JTextField.placeholderText", "10 chữ số, bắt đầu bằng 0");
        username.putClientProperty("JTextField.placeholderText", "3–40 ký tự, chữ không dấu, số hoặc . _ -");
        password.putClientProperty("JTextField.placeholderText", "Ít nhất 8 ký tự");
        password.putClientProperty("JPasswordField.showRevealButton", true);
        String[] labels = {"Họ và tên", "Số điện thoại", "Tên đăng nhập", "Mật khẩu", "Xác nhận mật khẩu"};
        JTextField[] inputs = {name, phone, username, password, confirm};
        for (int i = 0; i < inputs.length; i++) {
            int y = 80 + 72 * i;
            put(page, label(labels[i], 14, INK, true), y, 22);
            put(page, inputs[i], y + 24, 40);
        }
        JButton register = primary("Tạo tài khoản", () -> {
            controller.registerCustomer(name.getText(), phone.getText(), username.getText(),
                    new String(password.getPassword()), new String(confirm.getPassword()));
            user.setText(username.getText().strip());
            greeting.setText("Đăng ký thành công. Nhập mật khẩu để đăng nhập.");
            greeting.setForeground(GREEN);
            showForm(form, pass);
        });
        confirm.addActionListener(e -> register.doClick());
        put(page, register, 448, 44);
        put(page, link("Quay lại đăng nhập", () -> showForm(form, user)), 496, 38);
        showForm(page, name);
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

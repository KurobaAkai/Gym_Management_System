package gym.view;

import gym.controller.GymController;
import gym.dao.*;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScreenTest {
    @Test void registrationScreen() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:signupScreen;MODE=MySQL", "sa", "")) {
            GymController c = new GymController(db);
            SwingUtilities.invokeAndWait(() -> {
                Ui.theme(false);
                try {
                    LoginPanel login = new LoginPanel(c, false, () -> {});
                    String signUp = "Chưa có tài khoản? Đăng ký ngay";
                    find(login, signUp).doClick();
                    paint(login, "register-small", 950, 570);
                    find(login, "Quay lại đăng nhập").doClick();
                    assertTrue(new MemberDao(db).all().isEmpty());
                    find(login, signUp).doClick();
                    paint(login, "register", 1160, 730);
                    Container page = find(login, "Tạo tài khoản").getParent();
                    var fields = java.util.Arrays.stream(page.getComponents())
                            .filter(JTextField.class::isInstance).map(JTextField.class::cast).toList();
                    assertEquals(5, fields.size());
                    fields.get(0).setText("Hà An");
                    fields.get(1).setText("0912345678");
                    fields.get(2).setText("haan");
                    fields.get(3).setText("signup123");
                    fields.get(4).setText("signup123");
                    find(login, "Tạo tài khoản").doClick();
                    JButton loginButton = find(login, "Đăng nhập");
                    for (Component item : loginButton.getParent().getComponents()) {
                        if (item instanceof JPasswordField password) {
                            assertEquals(0, password.getPassword().length);
                            password.setText("signup123");
                        } else if (item instanceof JTextField user) assertEquals("haan", user.getText());
                    }
                    loginButton.doClick();
                    assertTrue(c.account().isCustomer());
                    MainPanel home = new MainPanel(c, false, c::logout);
                    for (int i = 0; i < 4; i++) home.open(i);
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
            });
        }
    }

    @Test void screens() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:screens;MODE=MySQL", "sa", "")) {
            SampleData.initialize(db, true);
            SampleData.initialize(db, true);
            GymController c = new GymController(db);
            SwingUtilities.invokeAndWait(() -> {
                Ui.theme(false);
                try {
                    LoginPanel login = new LoginPanel(c, true, () -> {});
                    paint(login, "login", 1160, 730);
                    find(login, "Quản trị viên").doClick();
                    find(login, "Đăng nhập").doClick();
                    assertTrue(c.account().isAdmin());
                    assertEquals(15, c.members().size());
                    MainPanel app = new MainPanel(c, true, c::logout);
                    paint(app, "home", 1210, 750);
                    paint(app, "compact", 950, 570);
                    for (int i = 1; i <= 5; i++) {
                        find(app, MainPanel.MENU[i]).doClick();
                        paint(app, "page" + i, 1210, 750);
                    }
                    find(app, "Giao diện tối").doClick();
                    find(app, "Tổng quan").doClick();
                    paint(app, "dark", 1210, 750);
                    find(app, "Đăng xuất").doClick();
                    find(login, "Nhân viên").doClick();
                    find(login, "Đăng nhập").doClick();
                    assertFalse(c.account().isAdmin());
                    app.open(2);
                    assertNull(find(app, "+   Thêm HLV"));
                    Ui.theme(false);
                    for (String role : new String[]{"Huấn luyện viên", "Hội viên"}) {
                        find(login, role).doClick();
                        find(login, "Đăng nhập").doClick();
                        MainPanel personal = new MainPanel(c, true, c::logout);
                        String type = c.account().isTrainer() ? "trainer" : "customer";
                        assertNull(find(personal, "+   Đăng ký gói"));
                        assertNotNull(find(personal, c.account().isTrainer() ? "+   Giao bài tập" : "Hoàn thành"));
                        paint(personal, type, 1210, 750);
                        paint(personal, type + "-small", 950, 570);
                        if (c.account().isTrainer()) {
                            JButton edit = find(personal, "Sửa");
                            int x = SwingUtilities.convertPoint(edit, edit.getWidth(), 0, personal).x;
                            assertTrue(x <= 950);
                            assertEquals(1, c.workouts(c.roster().get(1).getId()).size());
                        }
                        for (int i = 1; i < 4; i++) {
                            personal.open(i);
                            paint(personal, type + i, 1210, 750);
                            assertNull(find(personal, "Ghi nhận ra"));
                        }
                        find(personal, "Đăng xuất").doClick();
                    }
                    DataTable<String> grid = new DataTable<>(List.of("Vũ","Đào","An"), new String[]{"Tên"}, s -> new Object[]{s});
                    JTable table = (JTable) ((JScrollPane)grid.getComponent(1)).getViewport().getView();
                    table.getRowSorter().toggleSortOrder(0);
                    table.setRowSelectionInterval(0,0);
                    assertEquals("An", grid.selected());
                    JPanel top = (JPanel)grid.getComponent(0);
                    JTextField query = (JTextField)((JPanel)top.getComponent(0)).getComponent(0);
                    query.setText("dao");
                    assertEquals(1, table.getRowCount());
                    table.setRowSelectionInterval(0,0);
                    assertEquals("Đào", grid.selected());
                    DataTable<String> amounts = new DataTable<>(List.of("1.000.000 đ","900.000 đ"),
                            new String[]{"Giá"}, value -> new Object[]{value});
                    amounts.numeric(0);
                    JTable money = (JTable) ((JScrollPane)amounts.getComponent(1)).getViewport().getView();
                    money.getRowSorter().toggleSortOrder(0);
                    money.setRowSelectionInterval(0,0);
                    assertEquals("900.000 đ", amounts.selected());
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
            });
        }
    }

    JButton find(Container p, String text) {
        for (Component item : p.getComponents()) {
            if (item instanceof JButton b && text.equals(b.getText())) return b;
            if (item instanceof Container child) {
                JButton b = find(child, text);
                if (b != null) return b;
            }
        }
        return null;
    }

    void layout(Container p) {
        p.doLayout();
        for (Component item : p.getComponents()) if (item instanceof Container child) layout(child);
    }

    void paint(JPanel p, String name, int w, int h) throws Exception {
        p.setSize(w,h);
        layout(p);
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        p.printAll(g);
        g.dispose();
        ImageIO.write(image, "png", new File("target/" + name + ".png"));
    }
}

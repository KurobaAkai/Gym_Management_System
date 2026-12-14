package gym.view;

import gym.controller.GymController;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import static gym.view.Ui.*;

public class MainPanel extends JPanel {
    static final String[] MENU = {"Tổng quan", "Hội viên", "Huấn luyện viên", "Gói tập", "Vào / ra", "Hóa đơn"};
    private final String[] sections;
    int selectedMember;
    final GymController controller;
    private final boolean demo;
    private final Runnable logout;
    private int current;

    public MainPanel(GymController controller, boolean demo, Runnable logout) {
        super(new BorderLayout());
        this.controller = controller;
        this.demo = demo;
        if (controller.account().isTrainer())
            sections = new String[]{"Giáo án", "Hội viên của tôi", "Lịch hướng dẫn", "Hồ sơ HLV"};
        else if (controller.account().isCustomer())
            sections = new String[]{"Giáo án của tôi", "Hồ sơ của tôi", "Lịch sử vào / ra", "Hóa đơn của tôi"};
        else sections = MENU;
        this.logout = logout;
        run(this, () -> open(0));
    }

    void refresh() throws Exception { open(current); }

    void open(int index) throws Exception {
        Pages pages = new Pages(this);
        JPanel content = !controller.account().isDesk() ? new CoachingPanel(this).page(index) : switch (index) {
            case 0 -> new Dashboard(this);
            case 1 -> pages.members();
            case 2 -> pages.trainers();
            case 3 -> pages.plans();
            case 4 -> pages.visits();
            default -> pages.invoices();
        };
        current = index;
        JPanel body = panel(new BorderLayout(0, 20));
        body.setBorder(pad(22, 24));
        JPanel top = panel(new BorderLayout());
        top.add(label(sections[index], 26, INK, true));
        JPanel tools = row(note("Hôm nay, " + date(LocalDate.now()) + "    "), button("Làm mới", this::refresh));
        if (controller.account().isDesk()) tools.add(primary("+   Đăng ký gói", () -> new Forms(this).register(null)));
        if (controller.account().isCustomer()) tools.add(primary("Cập nhật thể trạng", () -> new Forms(this).fitness()));
        top.add(tools, BorderLayout.EAST);
        body.add(top, BorderLayout.NORTH);
        body.add(content);
        removeAll();
        setBackground(BG);
        add(sidebar(), BorderLayout.WEST);
        add(body);
        revalidate();
        repaint();
    }

    private JPanel sidebar() {
        JPanel bar = new JPanel(new BorderLayout(0, 20));
        bar.setBackground(NAVY);
        bar.setBorder(pad(23, 14));
        bar.setPreferredSize(new Dimension(213, 500));
        JLabel logo = label("  GymPro", 24, Color.WHITE, true);
        logo.setIcon(new Symbol(2, new Color(0x78B7FF)));
        logo.setBorder(pad(2, 14));
        bar.add(logo, BorderLayout.NORTH);
        JPanel menu = panel(new GridLayout(0, 1, 0, 6));
        Color muted = new Color(0xA6B8D9);
        menu.add(label(controller.account().isDesk() ? "    QUẢN LÝ" : "    TẬP LUYỆN", 12, muted, true));
        for (int i = 0; i < sections.length; i++) {
            int index = i;
            menu.add(nav(i, sections[i], () -> open(index)));
        }
        JPanel holder = panel(new BorderLayout());
        holder.add(menu, BorderLayout.NORTH);
        bar.add(holder);
        var user = controller.account();
        JPanel account = stack(2, label("   " + user.getName(), 15, Color.WHITE, true),
                label("    " + user.getTitle() + (demo ? "  ·  Demo" : "  ·  MySQL"), 12, muted, false));
        bar.add(stack(7, nav(6, dark ? "Giao diện sáng" : "Giao diện tối", () -> {
            theme(!dark);
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) SwingUtilities.updateComponentTreeUI(window);
            refresh();
        }), account, nav(7, "Đăng xuất", logout::run)), BorderLayout.SOUTH);
        return bar;
    }

    private JButton nav(int index, String text, Task action) {
        JButton b = button(text, action);
        b.setForeground(index == current ? Color.WHITE : new Color(0xC8D6F1));
        b.setBackground(index == current ? BLUE : NAVY);
        b.setFont(font(14, index == current));
        b.putClientProperty("FlatLaf.style", "borderWidth:0; focusWidth:0; hoverBackground:#304D8F; arc:16");
        b.setHorizontalAlignment(SwingConstants.LEFT);
        int icon = index;
        if (index < 4 && !controller.account().isDesk()) icon = new int[]{2, 1, 4, 5}[index];
        b.setIcon(new Symbol(icon, b.getForeground()));
        b.setIconTextGap(12);
        b.setPreferredSize(new Dimension(184, 42));
        return b;
    }
}

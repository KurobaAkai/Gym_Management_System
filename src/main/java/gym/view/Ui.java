package gym.view;

import com.formdev.flatlaf.*;
import gym.model.GymException;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.text.*;
import java.util.Locale;

public final class Ui {
    static final Color BLUE = new Color(0x2859ED), NAVY = new Color(0x101C37);
    static Color BG, PAPER, INK, GRAY, LINE, ACCENT, GREEN, ORANGE;
    static boolean dark;

    public static void theme(boolean night) {
        dark = night;
        if (night) FlatDarkLaf.setup(); else FlatLightLaf.setup();
        BG = new Color(dark ? 0x101725 : 0xF3F6FC);
        PAPER = new Color(dark ? 0x1C263A : 0xFFFFFF);
        INK = new Color(dark ? 0xF0F4FF : 0x132243);
        GRAY = new Color(dark ? 0xABBAD5 : 0x637492);
        LINE = new Color(dark ? 0x33405A : 0xE7ECF5);
        ACCENT = new Color(dark ? 0x84AAFF : 0x2554DE);
        GREEN = new Color(dark ? 0x4CDEC0 : 0x00866D);
        ORANGE = new Color(dark ? 0xFFBE7A : 0xB85914);
        UIManager.put("defaultFont", font(14, false));
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.minimumHeight", 38);
        UIManager.put("Button.minimumWidth", 30);
        UIManager.put("TextComponent.selectAllOnFocusPolicy", "always");
        UIManager.put("Panel.background", PAPER);
        UIManager.put("Table.background", PAPER);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", dark ? new Color(0x243F70) : new Color(0xE9F0FF));
        UIManager.put("Table.selectionForeground", ACCENT);
        UIManager.put("TableHeader.background", BG);
        UIManager.put("TableHeader.foreground", GRAY);
        UIManager.put("TableHeader.height", 40);
        UIManager.put("ScrollBar.width", 10);
    }

    static Font font(int size, boolean bold) { return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size); }
    static EmptyBorder pad(int y, int x) { return new EmptyBorder(y, x, y, x); }
    static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(font(size, bold));
        l.setForeground(color);
        return l;
    }
    static JLabel title(String text) { return label(text, 17, INK, true); }
    static JLabel note(String text) { return label(text, 13, GRAY, false); }

    static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }
    static JPanel row(Component... items) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (Component item : items) p.add(item);
        return p;
    }
    static JPanel stack(int gap, JComponent... items) {
        JPanel p = panel(new GridLayout(0, 1, 0, gap));
        for (JComponent item : items) p.add(item);
        return p;
    }
    static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D brush = smooth(g);
                brush.setColor(PAPER);
                brush.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                brush.setColor(LINE);
                brush.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 22, 22);
                brush.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(pad(17, 20));
        return p;
    }
    static Graphics2D smooth(Graphics g) {
        Graphics2D b = (Graphics2D) g.create();
        b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return b;
    }

    interface Task { void run() throws Exception; }

    static void run(Component parent, Task task) {
        try {
            task.run();
        } catch (Exception e) {
            if (!(e instanceof GymException)) e.printStackTrace();
            String message = e instanceof GymException ? e.getMessage() : "Không thể xử lý. Hãy kiểm tra kết nối dữ liệu.";
            JOptionPane.showMessageDialog(parent, message, "GymPro", JOptionPane.WARNING_MESSAGE);
        }
    }

    static JButton button(String text, Task task) {
        JButton b = new JButton(text);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(5, 13, 5, 13));
        b.addActionListener(e -> run(b, task));
        return b;
    }
    static JButton primary(String text, Task task) {
        JButton b = button(text, task);
        b.setBackground(BLUE);
        b.setForeground(Color.WHITE);
        b.setFont(font(14, true));
        return b;
    }

    static String money(long n) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(n) + " đ";
    }
    static String date(LocalDate d) { return d == null ? "—" : d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
    static String time(LocalDateTime d) { return d == null ? "Đang tập" : d.format(DateTimeFormatter.ofPattern("HH:mm • dd/MM/yyyy")); }
    static String code(int id) { return "HV%04d".formatted(id); }
}

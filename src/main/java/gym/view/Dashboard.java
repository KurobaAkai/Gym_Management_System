package gym.view;

import gym.model.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.time.*;
import java.util.List;
import java.util.*;
import javax.swing.*;
import static gym.view.Ui.*;

class Dashboard extends JPanel {
    private final LocalDate today = LocalDate.now();
    private final MainPanel main;

    Dashboard(MainPanel main) throws Exception {
        super(new BorderLayout(0, 16));
        this.main = main;
        setOpaque(false);
        List<Member> members = main.controller.members();
        List<Visit> visits = main.controller.visits();
        List<Invoice> invoices = main.controller.invoices();
        int active = 0, inside = 0, entries = 0;
        List<Member> soon = new ArrayList<>();
        for (Member m : members) {
            if (m.isActive(today)) active++;
            if (m.status(today).equals("Sắp hết hạn")) soon.add(m);
        }
        soon.sort(Comparator.comparing(Member::getExpiry));
        for (Visit v : visits) {
            if (v.isOpen()) inside++;
            if (v.entered().toLocalDate().equals(today)) entries++;
        }
        long[] revenue = new long[6];
        for (Invoice bill : invoices) {
            for (int i = 0; i < 6; i++) {
                YearMonth month = YearMonth.from(today).minusMonths(5-i);
                if (YearMonth.from(bill.paidAt()).equals(month)) revenue[i] += bill.amount();
            }
        }

        JPanel stats = panel(new GridLayout(1,4,14,0));
        stats.add(metric("Hội viên", "" + members.size(), 1, ACCENT));
        stats.add(metric("Còn hạn", "" + active, 3, GREEN));
        stats.add(metric("Vào hôm nay", "" + entries, 4, ORANGE));
        stats.add(metric("Trong phòng", "" + inside, 2, new Color(0x9360ED)));
        add(stats, BorderLayout.NORTH);

        JPanel left = panel(new GridLayout(2,1,0,16));
        JPanel right = panel(new GridLayout(2,1,0,16));
        JPanel chart = card(new BorderLayout(0, 12));
        JPanel header = panel(new BorderLayout());
        header.add(title("Doanh thu"));
        header.add(note("6 tháng • triệu đồng"), BorderLayout.EAST);
        chart.add(header, BorderLayout.NORTH);
        chart.add(new Chart(revenue));
        left.add(chart);
        JPanel newest = section("Hóa đơn gần đây", 5);
        JPanel bills = panel(new GridLayout(4,1));
        for (Invoice b : invoices.subList(0, Math.min(4, invoices.size()))) {
            bills.add(line(b.memberName(), b.planName(), money(b.amount()), GREEN));
        }
        if (invoices.isEmpty()) bills.add(note("Chưa có hóa đơn."));
        newest.add(bills);
        left.add(newest);

        JPanel income = card(new BorderLayout(0, 8));
        income.add(title("Thu tháng " + today.getMonthValue()), BorderLayout.NORTH);
        JPanel sum = stack(2, label(money(revenue[5]), 24, ACCENT, true), note("Tổng tiền đã ghi nhận"));
        income.add(sum);
        income.add(stack(6, primary("Ghi nhận vào phòng", () -> new Forms(main).enter(null)),
                button("+   Thêm hội viên", () -> new Forms(main).member(null))), BorderLayout.SOUTH);
        right.add(income);
        JPanel expiring = section("Sắp hết hạn", 1);
        JPanel list = panel(new GridLayout(4,1));
        for (Member m : soon.subList(0, Math.min(4, soon.size()))) {
            list.add(line(m.getName(), "", date(m.getExpiry()), ORANGE));
        }
        if (soon.isEmpty()) list.add(note("Không có gói sắp hết hạn."));
        expiring.add(list);
        right.add(expiring);

        JPanel grid = panel(new GridBagLayout());
        GridBagConstraints cell = new GridBagConstraints();
        cell.fill = GridBagConstraints.BOTH;
        cell.weighty = 1;
        cell.weightx = 0.61;
        cell.insets = new Insets(0,0,0,14);
        left.setPreferredSize(new Dimension(0, 480));
        right.setPreferredSize(new Dimension(0, 480));
        grid.add(left, cell);
        cell.weightx = 0.39;
        cell.insets = new Insets(0,0,0,0);
        grid.add(right, cell);
        JScrollPane scroll = new JScrollPane(grid, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        add(scroll);
    }

    private JPanel metric(String caption, String value, int icon, Color color) {
        JPanel p = card(new BorderLayout(0, 5));
        p.setBorder(pad(14,16));
        JLabel l = label(caption, 13, GRAY, true);
        l.setIcon(new Symbol(icon,color));
        l.setIconTextGap(8);
        p.add(l, BorderLayout.NORTH);
        p.add(label(value, 28, INK, true));
        return p;
    }

    private JPanel section(String text, int page) {
        JPanel p = card(new BorderLayout(0, 6));
        JPanel head = panel(new BorderLayout());
        head.add(title(text));
        JButton more = button("Xem tất cả  ›", () -> main.open(page));
        more.setForeground(ACCENT);
        more.setFont(font(13,true));
        more.putClientProperty("JButton.buttonType", "borderless");
        head.add(more, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);
        return p;
    }

    private JPanel line(String name, String detail, String value, Color color) {
        JPanel p = panel(new BorderLayout(12,0));
        JLabel person = label(name, 14, INK, true);
        person.setToolTipText(name);
        if (detail.isEmpty()) p.add(person);
        else {
            p.add(person, BorderLayout.WEST);
            p.add(note(detail));
        }
        p.add(label(value, 13, color, true), BorderLayout.EAST);
        return p;
    }

    private class Chart extends JComponent {
        private final long[] values;
        Chart(long[] values) { this.values = values; }

        protected void paintComponent(Graphics graphics) {
            Graphics2D g = smooth(graphics);
            double peak = Math.max(1, Arrays.stream(values).max().orElse(0) / 1000000.0);
            int w = getWidth()-60, h = getHeight()-45;
            g.setFont(font(12, false));
            for (int i = 0; i <= 3; i++) {
                int y = h+16 - h*i/3;
                g.setColor(LINE);
                g.drawLine(36, y, w+38, y);
                g.setColor(GRAY);
                g.drawString("%.1f".formatted(peak*i/3), 0, y+4);
            }
            Path2D path = new Path2D.Double();
            for (int i = 0; i < 6; i++) {
                int x = 36 + i*w/5;
                int y = h+16 - (int)(values[i] / 1000000.0 / peak*h);
                if (i == 0) path.moveTo(x,y); else path.lineTo(x,y);
                g.setColor(GRAY);
                g.drawString("T" + today.minusMonths(5-i).getMonthValue(), x-9,h+39);
                g.setColor(ACCENT);
                g.fillOval(x-4,y-4,8,8);
            }
            g.setStroke(new BasicStroke(3,1,1));
            g.setColor(ACCENT);
            g.draw(path);
            path.lineTo(w+36,h+16);
            path.lineTo(36,h+16);
            g.setPaint(new GradientPaint(0,0,new Color(45,103,255,100),0,h+16,new Color(45,103,255,4)));
            g.fill(path);
            g.dispose();
        }
    }
}

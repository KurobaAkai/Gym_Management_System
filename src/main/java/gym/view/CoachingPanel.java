package gym.view;

import gym.controller.GymController;
import gym.model.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import static gym.view.Ui.*;

class CoachingPanel {
    private final MainPanel main;
    private final GymController c;
    private final boolean trainer;

    CoachingPanel(MainPanel main) {
        this.main = main;
        c = main.controller;
        trainer = c.account().isTrainer();
    }

    JPanel page(int index) throws Exception {
        if (index == 0) return program();
        if (trainer) return switch (index) {
            case 1 -> roster();
            case 2 -> schedule();
            default -> info();
        };
        return switch (index) {
            case 1 -> info();
            case 2 -> new Pages(main).visits();
            default -> new Pages(main).invoices();
        };
    }

    private void select(Member m) throws Exception {
        main.selectedMember = m.getId();
        main.open(0);
    }

    private JPanel roster() throws Exception {
        var table = new DataTable<>(c.roster(), new String[]{"Mã HV","Họ tên","Điện thoại","Hạn tập","Trạng thái"},
                m -> new Object[]{m.getCode(), m.getName(), m.getPhone(), date(m.getExpiry()), m.status(LocalDate.now())});
        table.widths(88,170,120,120,130);
        table.chronological(3);
        table.action(primary("Mở giáo án", () -> select(table.selected())));
        return table;
    }

    private JPanel schedule() throws Exception {
        record Entry(Member member, Workout workout) {}
        List<Entry> entries = new ArrayList<>();
        for (Member m : c.roster()) {
            for (Workout w : c.workouts(m.getId())) entries.add(new Entry(m,w));
        }
        entries.sort(Comparator.comparing(e -> e.workout().scheduled()));
        var table = new DataTable<>(entries, new String[]{"Lịch tập","Hội viên","Bài tập","Khối lượng","Trạng thái"},
                e -> new Object[]{time(e.workout().scheduled()), e.member().getName(), e.workout().exercise(),
                        e.workout().volume(), e.workout().status()}, "Tất cả bài", "Chưa tập", "Đã hoàn thành");
        table.widths(175,165,180,140,145);
        table.chronological(0);
        table.action(primary("Mở giáo án", () -> select(table.selected().member())));
        return table;
    }

    private JPanel program() throws Exception {
        JPanel content = panel(new BorderLayout(0,14));
        Member member;
        if (trainer) {
            List<Member> roster = c.roster();
            if (roster.isEmpty()) {
                content.add(title("Chưa có hội viên được phân công. Hãy liên hệ quản trị viên."));
                return content;
            }
            JComboBox<Member> choose = new JComboBox<>(roster.toArray(new Member[0]));
            for (Member m : roster) if (m.getId() == main.selectedMember) choose.setSelectedItem(m);
            member = (Member) choose.getSelectedItem();
            main.selectedMember = member.getId();
            choose.setPreferredSize(new Dimension(295,40));
            choose.addActionListener(e -> run(choose, () -> select((Member) choose.getSelectedItem())));
            JPanel controls = panel(new BorderLayout());
            controls.add(row(note("Hội viên   "), choose), BorderLayout.WEST);
            controls.add(primary("+   Giao bài tập", () -> new Forms(main).exercise(member, null)), BorderLayout.EAST);
            content.add(controls, BorderLayout.NORTH);
        } else member = c.myMember();

        List<Workout> workouts = c.workouts(member.getId());
        FitnessProfile profile = c.fitness(member.getId());
        JPanel list = new JPanel(new GridBagLayout()) {
            // Bám chiều rộng vùng cuộn để nút thao tác luôn nằm trong cửa sổ.
            public Dimension getPreferredSize() {
                return new Dimension(1, super.getPreferredSize().height);
            }
        };
        list.setOpaque(false);
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(0,0,12,6);
        list.add(banner(member, profile, workouts), cell);
        if (profile != null && !profile.preferences().isBlank()) {
            JPanel note = card(new BorderLayout(16,0));
            note.setBorder(pad(12,18));
            note.add(label("Lưu ý thể trạng",14,ACCENT,true), BorderLayout.WEST);
            note.add(details(profile.preferences()));
            list.add(note, cell);
        }
        if (workouts.isEmpty()) list.add(note("Chưa có bài tập trong giáo án."), cell);
        String group = "";
        for (Workout w : workouts) {
            String heading = w.completed() ? "Đã hoàn thành" : day(w.scheduled().toLocalDate());
            if (!heading.equals(group)) {
                list.add(title(heading), cell);
                group = heading;
            }
            list.add(exercise(member, w), cell);
        }
        cell.weighty = 1;
        list.add(Box.createVerticalGlue(), cell);
        JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(28);
        content.add(scroll);
        return content;
    }

    private String day(LocalDate day) {
        if (day.equals(LocalDate.now())) return "Hôm nay   ·   " + date(day);
        if (day.isBefore(LocalDate.now())) return "Cần xem lại   ·   " + date(day);
        return "Sắp tới   ·   " + date(day);
    }

    private JPanel banner(Member m, FitnessProfile p, List<Workout> rows) {
        int done = (int)rows.stream().filter(Workout::completed).count();
        JPanel hero = new JPanel(new BorderLayout(16,0)) {
            protected void paintComponent(Graphics g) {
                Graphics2D b = smooth(g);
                b.setPaint(new GradientPaint(0,0,new Color(0x133179),getWidth(),getHeight(),BLUE));
                b.fillRoundRect(0,0,getWidth(),getHeight(),24,24);
                b.setColor(new Color(255,255,255,30));
                for (int i=0; i<9; i++) b.drawOval(getWidth()-350+i*10,-210+i*5,430,450);
                b.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(pad(18,24));
        Color pale = new Color(0xD3E3FF);
        JLabel name = label(m.getName() + "    /    " + m.getCode(),14,pale,true);
        JLabel goal = label(p == null ? "Chưa chia sẻ mục tiêu" : p.goal(),23,Color.WHITE,true);
        goal.setToolTipText(goal.getText());
        JLabel level = label(p == null ? "Hội viên có thể cập nhật thể trạng trong hồ sơ." : p.experience(),14,pale,false);
        level.setToolTipText(level.getText());
        hero.add(stack(2, name, goal, level));
        JProgressBar bar = new JProgressBar(0, Math.max(rows.size(),1));
        bar.setValue(done);
        bar.setForeground(new Color(0x62F1D4));
        bar.setBackground(new Color(0x497BEE));
        bar.setPreferredSize(new Dimension(168,8));
        JPanel progress = panel(new BorderLayout(0,10));
        progress.add(label(done + " / " + rows.size() + " bài hoàn thành",15,Color.WHITE,true));
        progress.add(bar, BorderLayout.SOUTH);
        JPanel holder = panel(new GridBagLayout());
        holder.add(progress);
        hero.add(holder, BorderLayout.EAST);
        return hero;
    }

    static JTextArea details(String content) {
        JTextArea text = new JTextArea(content);
        text.setFont(font(14,false));
        text.setForeground(GRAY);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setBorder(null);
        text.setColumns(22);
        text.setSize(330, Short.MAX_VALUE);
        return text;
    }

    private JPanel exercise(Member member, Workout w) {
        JPanel item = card(new BorderLayout(16,0));
        JLabel icon = new JLabel(new Symbol(w.completed() ? 4 : 2, w.completed() ? GREEN : ACCENT));
        icon.setPreferredSize(new Dimension(30,36));
        item.add(icon, BorderLayout.WEST);
        JPanel body = panel(new BorderLayout(0,5));
        JLabel title = title(w.exercise());
        title.setToolTipText(w.exercise());
        body.add(title, BorderLayout.NORTH);
        String timing = time(w.scheduled());
        JLabel amount = label(timing + "     •     " + w.volume(), 14, ACCENT, true);
        amount.setToolTipText(w.volume());
        body.add(amount);
        String extra = w.guidance();
        if (w.feedback() != null && !w.feedback().isBlank()) extra += "\nPhản hồi  •  " + w.feedback();
        if (!extra.isBlank()) body.add(details(extra.strip()), BorderLayout.SOUTH);
        item.add(body);
        JPanel actions = panel(new GridBagLayout());
        if (w.completed()) actions.add(label("Đã hoàn thành",14,GREEN,true));
        else if (trainer) {
            actions.add(row(button("Sửa", () -> new Forms(main).exercise(member,w)), button("Hủy bài", () -> {
                if (JOptionPane.showConfirmDialog(main, "Hủy bài " + w.exercise() + "?", "Giáo án",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    c.cancel(w);
                    main.refresh();
                }
            })));
        } else if (w.scheduled().toLocalDate().isAfter(LocalDate.now())) actions.add(note("Chưa đến ngày tập"));
        else actions.add(primary("Hoàn thành", () -> new Forms(main).complete(w)));
        item.add(actions, BorderLayout.EAST);
        return item;
    }

    private JPanel info() throws Exception {
        Trainer coach = c.myTrainer();
        JPanel rows = panel(new GridLayout(0,1,0,8));
        if (!trainer) {
            Member m = c.myMember();
            LocalDate today = LocalDate.now();
            String active = "Chưa có gói còn hạn";
            for (Invoice bill : c.invoices()) {
                if (!today.isBefore(bill.start()) && !today.isAfter(bill.end())) active = bill.planName();
            }
            rows.add(title(m.toString()));
            rows.add(note("Điện thoại    " + m.getPhone()));
            rows.add(title("Gói hiện tại    •    " + active));
            rows.add(note("Hạn tập sau gia hạn    " + date(m.getExpiry()) + "    /    " + m.status(today)));
        }
        if (coach == null) rows.add(title("Chưa phân công huấn luyện viên"));
        else {
            rows.add(title("HLV    •    " + coach.getName() + (coach.isWorking() ? "" : "  (tạm nghỉ)")));
            rows.add(note("Chuyên môn    " + coach.getSpecialty()));
            rows.add(note("Ca làm    " + coach.getSchedule()));
            rows.add(note("Điện thoại    " + coach.getPhone()));
        }
        JPanel box = card(new BorderLayout());
        box.add(rows);
        JPanel result = panel(new BorderLayout());
        result.add(box, BorderLayout.NORTH);
        return result;
    }
}

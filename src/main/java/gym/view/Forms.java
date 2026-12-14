package gym.view;

import gym.controller.GymController;
import gym.model.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import static gym.view.Ui.*;

class Forms {
    private final MainPanel main;
    private final GymController c;
    private final JPanel form = panel(new GridLayout(0,1,0,7));

    Forms(MainPanel main) {
        this.main = main;
        c = main.controller;
        form.setBorder(pad(6, 4));
    }

    private void field(String caption, JComponent input) {
        JPanel line = panel(new BorderLayout(12, 0));
        JLabel label = label(caption, 14, INK, true);
        label.setPreferredSize(new Dimension(135, 38));
        line.add(label, BorderLayout.WEST);
        input.setPreferredSize(new Dimension(270, 38));
        line.add(input);
        form.add(line);
    }

    private JTextField text(String caption, String value) {
        JTextField input = new JTextField(value);
        field(caption, input);
        return input;
    }

    private long number(JTextField input) {
        try {
            return Long.parseLong(input.getText().strip());
        } catch (NumberFormatException e) {
            throw new GymException("Hãy nhập số nguyên, không dùng dấu phân cách.");
        }
    }

    private void show(String title, String confirm, Task save) throws Exception {
        while (true) {
            int result = JOptionPane.showOptionDialog(main, form, title, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, new String[]{confirm, "Hủy"}, confirm);
            if (result != 0) return;
            try {
                save.run();
                break;
            } catch (GymException e) {
                JOptionPane.showMessageDialog(main, e.getMessage(), "Kiểm tra dữ liệu", JOptionPane.WARNING_MESSAGE);
            }
        }
        main.refresh();
    }

    void account(Person person) throws Exception {
        String existing = c.username(person);
        if (existing != null) {
            JOptionPane.showMessageDialog(main, "Tên đăng nhập của " + person + " là " + existing);
            return;
        }
        JTextField user = text("Tên đăng nhập", "");
        JPasswordField password = new JPasswordField();
        password.putClientProperty("JPasswordField.showRevealButton", true);
        field("Mật khẩu", password);
        form.add(note("Dùng mật khẩu riêng có ít nhất 8 ký tự."));
        show("Cấp tài khoản cho " + person, "Tạo tài khoản", () ->
                c.createAccount(person, user.getText(), new String(password.getPassword())));
    }

    void fitness() throws Exception {
        FitnessProfile profile = c.fitness(c.myMember().getId());
        JTextField goal = text("Mục tiêu", profile == null ? "" : profile.goal());
        JTextField level = text("Kinh nghiệm", profile == null ? "" : profile.experience());
        JTextField notes = text("Lưu ý thể trạng", profile == null ? "" : profile.preferences());
        notes.putClientProperty("JTextField.placeholderText", "Sở thích, giới hạn vận động…");
        form.add(note("HLV đang phụ trách bạn có thể xem thông tin này."));
        show("Hồ sơ tập luyện", "Lưu thay đổi", () ->
                c.updateFitness(new FitnessProfile(goal.getText(), level.getText(), notes.getText())));
    }

    void exercise(Member m, Workout old) throws Exception {
        var profile = c.fitness(m.getId());
        if (profile != null) {
            JLabel summary = note(profile.goal() + "    •    " + profile.experience());
            summary.setPreferredSize(new Dimension(410, 38));
            summary.setToolTipText(summary.getText());
            form.add(summary);
            if (!profile.preferences().isBlank()) {
                JTextArea notes = CoachingPanel.details(profile.preferences());
                notes.setSize(405, Short.MAX_VALUE);
                JScrollPane scroll = new JScrollPane(notes);
                scroll.setPreferredSize(new Dimension(415,48));
                form.add(scroll);
            }
        }
        var date = old == null ? java.time.LocalDateTime.now().withSecond(0).withNano(0) : old.scheduled();
        JSpinner when = new JSpinner(new SpinnerDateModel());
        var editor = new JSpinner.DateEditor(when, "dd/MM/yyyy HH:mm");
        editor.getFormat().setLenient(false);
        when.setEditor(editor);
        when.setValue(java.sql.Timestamp.valueOf(date));
        field("Ngày và giờ", when);
        JTextField title = text("Bài tập", old == null ? "" : old.exercise());
        JTextField volume = text("Khối lượng", old == null ? "" : old.volume());
        volume.putClientProperty("JTextField.placeholderText", "Số hiệp × số lần hoặc thời lượng");
        JTextField note = text("HLV hướng dẫn", old == null ? "" : old.guidance());
        show((old == null ? "Giao bài cho " : "Chỉnh bài của ") + m.getName(), "Lưu bài tập", () -> {
            try { when.commitEdit(); }
            catch (java.text.ParseException ex) { throw new GymException("Kiểm tra lại ngày và giờ tập."); }
            var scheduled = ((java.util.Date)when.getValue()).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
            c.assign(new Workout(old == null ? 0 : old.id(), m.getId(), c.account().getProfileId(), scheduled,
                    title.getText(), volume.getText(), note.getText(), false, null));
        });
    }

    void complete(Workout w) throws Exception {
        if (w.scheduled().toLocalDate().isAfter(LocalDate.now()))
            throw new GymException("Bạn có thể xác nhận từ ngày được giao tập.");
        JTextField feedback = text("Cảm nhận", "");
        feedback.putClientProperty("JTextField.placeholderText", "Gửi lời nhắn cho HLV (tùy chọn)");
        show(w.exercise(), "Xác nhận hoàn thành", () -> c.complete(w.id(), feedback.getText()));
    }

    void member(Member m) throws Exception {
        boolean add = m == null;
        JTextField name = text("Họ và tên", add ? "" : m.getName());
        JTextField phone = text("Điện thoại", add ? "" : m.getPhone());
        JComboBox<Object> coach = new JComboBox<>();
        coach.addItem("Chưa phân công");
        for (Trainer t : c.trainers()) {
            if (t.isWorking()) {
                coach.addItem(t);
                if (!add && m.getTrainerId() == t.getId()) coach.setSelectedItem(t);
            }
        }
        field("Huấn luyện viên", coach);
        if (!add && m.getTrainerId() != 0 && coach.getSelectedIndex() == 0)
            form.add(note("HLV cũ tạm nghỉ. Hãy chọn lại HLV hoặc bỏ phân công."));
        if (!add && m.getTrainerId() != 0) form.add(note("Đổi hoặc bỏ HLV sẽ hủy các bài chưa hoàn thành của HLV cũ."));
        show(add ? "Thêm hội viên" : "Sửa " + m.getCode(), "Lưu", () -> {
            int trainerId = coach.getSelectedItem() instanceof Trainer t ? t.getId() : 0;
            if (add) c.save(new Member(name.getText(), phone.getText(), trainerId));
            else c.save(new Member(m.getId(), name.getText(), phone.getText(), trainerId, m.getExpiry()));
        });
    }

    void trainer(Trainer t) throws Exception {
        boolean add = t == null;
        JTextField name = text("Họ và tên", add ? "" : t.getName());
        JTextField phone = text("Điện thoại", add ? "" : t.getPhone());
        JTextField specialty = text("Chuyên môn", add ? "" : t.getSpecialty());
        JTextField schedule = text("Ca làm", add ? "" : t.getSchedule());
        JTextField salary = text("Lương (đ)", add ? "" : "" + t.getSalary());
        JCheckBox working = new JCheckBox("Đang làm việc", add || t.isWorking());
        field("Trạng thái", working);
        show(add ? "Thêm huấn luyện viên" : "Sửa " + t.getCode(), "Lưu", () ->
                c.save(new Trainer(add ? 0 : t.getId(), name.getText(), phone.getText(), specialty.getText(),
                        schedule.getText(), number(salary), working.isSelected())));
    }

    void plan(Plan p) throws Exception {
        boolean add = p == null;
        JTextField name = text("Tên gói", add ? "" : p.getName());
        JSpinner months = new JSpinner(new SpinnerNumberModel(add ? 1 : p.getMonths(), 1, 36, 1));
        field("Số tháng", months);
        JTextField price = text("Giá gói (đ)", add ? "" : "" + p.getPrice());
        show(add ? "Thêm gói tập" : "Sửa gói tập", "Lưu", () ->
                c.save(new Plan(add ? 0 : p.getId(), name.getText(), (int) months.getValue(), number(price))));
    }

    private JComboBox<Member> memberList(Member selected) throws Exception {
        List<Member> members = c.members();
        if (members.isEmpty()) throw new GymException("Hãy tạo hội viên trước.");
        JComboBox<Member> box = new JComboBox<>(members.toArray(new Member[0]));
        if (selected != null && members.stream().noneMatch(m -> m.getId() == selected.getId()))
            throw new GymException("Hội viên đã được lưu trữ. Hãy làm mới danh sách.");
        for (Member m : members) {
            if (selected != null && selected.getId() == m.getId()) box.setSelectedItem(m);
        }
        field("Hội viên", box);
        return box;
    }

    void enter(Member selected) throws Exception {
        JComboBox<Member> people = memberList(selected);
        JLabel status = note("");
        field("Hạn tập", status);
        Runnable update = () -> {
            Member m = (Member) people.getSelectedItem();
            status.setText(m.status(LocalDate.now()) + "   •   " + date(m.getExpiry()));
        };
        update.run();
        people.addActionListener(e -> update.run());
        show("Ghi nhận vào phòng", "Vào phòng", () -> c.checkIn(((Member)people.getSelectedItem()).getId()));
    }

    void register(Member selected) throws Exception {
        JComboBox<Member> people = memberList(selected);
        List<Plan> catalog = c.plans();
        if (catalog.isEmpty()) throw new GymException("Quản trị viên cần thêm gói tập trước.");
        JComboBox<Plan> plans = new JComboBox<>(catalog.toArray(new Plan[0]));
        field("Gói tập", plans);
        JLabel dates = note("");
        field("Thời gian tập", dates);
        JLabel amount = label("", 18, ACCENT, true);
        field("Cần thu", amount);
        JComboBox<String> method = new JComboBox<>(new String[]{"Tiền mặt","Chuyển khoản"});
        field("Thanh toán", method);
        JTextField payment = text("Tiền / Mã GD", "");
        JLabel info = note("");
        form.add(info);

        Runnable preview = () -> {
            Member member = (Member) people.getSelectedItem();
            Plan plan = (Plan) plans.getSelectedItem();
            LocalDate start = member.nextStart(LocalDate.now());
            dates.setText(date(start) + "   →   " + date(plan.endDate(start)));
            amount.setText(money(plan.getPrice()));
            boolean cash = method.getSelectedIndex() == 0;
            payment.putClientProperty("JTextField.placeholderText", cash ? "Số tiền khách đưa (đ)" : "Mã chuyển khoản đã đối chiếu");
            if (!cash) {
                info.setText("Chỉ ghi nhận khi đã kiểm tra tiền về tài khoản.");
            } else {
                try {
                    long change = new CashPayment(number(payment)).change(plan.getPrice());
                    info.setText("Tiền trả lại   " + money(change));
                } catch (GymException ex) {
                    info.setText("Nhập đủ số tiền khách đưa, ví dụ 500000.");
                }
            }
        };
        preview.run();
        people.addActionListener(e -> preview.run());
        plans.addActionListener(e -> preview.run());
        method.addActionListener(e -> { payment.setText(""); preview.run(); });
        payment.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { preview.run(); }
            public void removeUpdate(DocumentEvent e) { preview.run(); }
            public void changedUpdate(DocumentEvent e) { preview.run(); }
        });
        show("Đăng ký / Gia hạn gói tập", "Xác nhận đã thu", () -> {
            PaymentMethod strategy;
            if (method.getSelectedIndex() == 0) strategy = new CashPayment(number(payment));
            else strategy = new BankTransfer(payment.getText());
            Member member = (Member) people.getSelectedItem();
            c.register(member.getId(), (Plan) plans.getSelectedItem(), strategy);
            JOptionPane.showMessageDialog(main, "Đã tạo hóa đơn cho " + member + ".", "GymPro", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}

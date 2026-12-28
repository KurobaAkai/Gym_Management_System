package gym.view;

import gym.controller.GymController;
import gym.model.*;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import static gym.view.Ui.*;

class Pages {
    private final MainPanel main;
    private final GymController c;
    private final boolean admin;

    Pages(MainPanel main) {
        this.main = main;
        c = main.controller;
        admin = c.account().isAdmin();
    }

    private void archive(String name, Ui.Task task) throws Exception {
        int choice = JOptionPane.showConfirmDialog(main,
                "Lưu trữ " + name + "? Dữ liệu sẽ ẩn khỏi danh sách.\nLịch sử vẫn được giữ. Không thể hoàn tác trong ứng dụng.",
                "Xác nhận lưu trữ", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            task.run();
            main.refresh();
        }
    }

    JPanel members() throws Exception {
        Map<Integer, String> trainers = new HashMap<>();
        for (Trainer t : c.trainers()) trainers.put(t.getId(), t.getName());
        String[] cols = {"Mã HV", "Họ tên", "Điện thoại", "HLV", "Hết hạn", "Trạng thái"};
        DataTable<Member> grid = new DataTable<>(c.members(), cols, m -> new Object[]{
                m.getCode(), m.getName(), m.getPhone(), trainers.getOrDefault(m.getTrainerId(), "—"),
                date(m.getExpiry()), m.status(LocalDate.now())},
                "Tất cả trạng thái", "Đang tập", "Sắp hết hạn", "Hết hạn", "Chưa đăng ký");
        grid.widths(84, 165, 120, 155, 110, 128);
        grid.chronological(4);
        grid.action(primary("+   Thêm hội viên", () -> new Forms(main).member(null)));
        grid.action(button("Sửa", () -> new Forms(main).member(grid.selected())));
        grid.action(button("Đăng ký / Gia hạn", () -> new Forms(main).register(grid.selected())));
        grid.action(button("Vào phòng", () -> new Forms(main).enter(grid.selected())));
        if (admin) grid.action(button("Tài khoản", () -> new Forms(main).account(grid.selected())));
        if (admin) grid.action(button("Lưu trữ", () -> {
            Member m = grid.selected();
            archive(m.toString(), () -> c.remove(m));
        }));
        return grid;
    }

    JPanel trainers() throws Exception {
        List<String> columns = new ArrayList<>(List.of("Mã HLV","Họ tên","Điện thoại","Chuyên môn","Ca làm","Trạng thái"));
        if (admin) columns.add("Lương tháng");
        DataTable<Trainer> grid = new DataTable<>(c.trainers(), columns.toArray(new String[0]), t -> {
            List<Object> row = new ArrayList<>(List.of(t.getCode(), t.getName(), t.getPhone(), t.getSpecialty(),
                    t.getSchedule(), t.isWorking() ? "Đang làm" : "Tạm nghỉ"));
            if (admin) row.add(money(t.getSalary()));
            return row.toArray();
        }, "Tất cả trạng thái", "Đang làm", "Tạm nghỉ");
        grid.widths(admin ? new int[]{88,160,120,120,125,110,136} : new int[]{88,160,120,120,125,110});
        if (admin) grid.numeric(6);
        if (admin) {
            grid.action(primary("+   Thêm HLV", () -> new Forms(main).trainer(null)));
            grid.action(button("Sửa", () -> new Forms(main).trainer(grid.selected())));
            grid.action(button("Tài khoản", () -> new Forms(main).account(grid.selected())));
            grid.action(button("Lưu trữ", () -> {
                Trainer t = grid.selected();
                archive(t.toString(), () -> c.remove(t));
            }));
        }
        return grid;
    }

    JPanel plans() throws Exception {
        String[] cols = {"Mã gói","Tên gói","Số tháng","Giá gói"};
        DataTable<Plan> grid = new DataTable<>(c.plans(), cols,
                p -> new Object[]{"GT%03d".formatted(p.getId()), p.getName(), p.getMonths(), money(p.getPrice())});
        grid.widths(100, 220, 110, 160);
        grid.numeric(2);
        grid.numeric(3);
        if (admin) {
            grid.action(primary("+   Thêm gói", () -> new Forms(main).plan(null)));
            grid.action(button("Sửa", () -> new Forms(main).plan(grid.selected())));
            grid.action(button("Lưu trữ", () -> {
                Plan p = grid.selected();
                archive(p.toString(), () -> c.remove(p));
            }));
        }
        return grid;
    }

    JPanel visits() throws Exception {
        String[] cols = {"Mã HV", "Hội viên", "Giờ vào", "Giờ ra", "Trạng thái"};
        DataTable<Visit> grid = new DataTable<>(c.visits(), cols, v -> new Object[]{
                code(v.memberId()), v.memberName(), time(v.entered()), v.isOpen() ? "—" : time(v.left()),
                v.isOpen() ? "Đang tập" : "Đã ra"}, "Tất cả lượt", "Đang tập", "Đã ra");
        grid.widths(90, 180, 174, 174, 115);
        grid.chronological(2);
        grid.chronological(3);
        if (!c.account().isDesk()) return grid;
        grid.action(primary("Ghi nhận vào", () -> new Forms(main).enter(null)));
        grid.action(button("Ghi nhận ra", () -> {
            Visit visit = grid.selected();
            if (!visit.isOpen()) throw new GymException("Lượt này đã kết thúc.");
            c.checkOut(visit.id());
            main.refresh();
        }));
        return grid;
    }

    JPanel invoices() throws Exception {
        String[] cols = {"Hóa đơn","Mã HV","Hội viên","Gói tập","Thành tiền","Hình thức","Thời gian thu"};
        DataTable<Invoice> grid = new DataTable<>(c.invoices(), cols, b -> new Object[]{
                b.code(), code(b.memberId()), b.memberName(), b.planName(), money(b.amount()), b.method(), time(b.paidAt())},
                "Tất cả hình thức", "Tiền mặt", "Chuyển khoản");
        grid.widths(92,85,160,112,124,136,174);
        grid.numeric(4);
        grid.chronological(6);
        grid.total(Invoice::amount);
        grid.action(primary("Chi tiết hóa đơn", () -> {
            Invoice b = grid.selected();
            String text = code(b.memberId()) + "   •   " + b.memberName() + "\nGói " + b.planName()
                    + "   •   " + date(b.start()) + " – " + date(b.end()) + "\nThu lúc " + time(b.paidAt())
                    + "\n" + b.method() + (b.reference() == null ? "" : "   •   " + b.reference())
                    + "\n\nĐã thu   " + money(b.amount());
            JOptionPane.showMessageDialog(main, text, b.code(), JOptionPane.PLAIN_MESSAGE);
        }));
        return grid;
    }
}

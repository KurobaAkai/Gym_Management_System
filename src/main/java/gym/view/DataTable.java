package gym.view;

import gym.model.GymException;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.Normalizer;
import java.util.List;
import java.util.function.*;
import static gym.view.Ui.*;

class DataTable<T> extends JPanel {
    private final List<T> items;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JPanel actions = row();
    private final JLabel count = note("");
    private final JTextField query = new JTextField(19);
    private final JComboBox<String> filter;
    private ToLongFunction<T> price;

    DataTable(List<T> items, String[] columns, Function<T, Object[]> toRow, String... options) {
        super(new BorderLayout(0, 12));
        this.items = items;
        setOpaque(false);
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (T item : items) model.addRow(toRow.apply(item));
        table = new JTable(model) {
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getParent().getWidth() >= getPreferredSize().width;
            }
        };
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(46);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(font(13,true));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int r, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, r, col);
                setBorder(pad(0, 9));
                setToolTipText(getText());
                if (!selected) {
                    setForeground(switch (getText()) {
                        case "Đang tập", "Đang làm" -> GREEN;
                        case "Hết hạn", "Sắp hết hạn", "Tạm nghỉ" -> ORANGE;
                        default -> col == 0 ? ACCENT : INK;
                    });
                }
                return this;
            }
        });
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        filter = new JComboBox<>(options);
        filter.addActionListener(e -> applyFilter());
        query.putClientProperty("JTextField.placeholderText", "Tìm kiếm trong bảng…");
        query.putClientProperty("JTextField.showClearButton", true);
        query.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        JPanel top = panel(new BorderLayout());
        JPanel filters = row(query);
        if (options.length > 0) filters.add(filter);
        top.add(filters, BorderLayout.WEST);
        top.add(count, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        add(scroll);
        add(actions, BorderLayout.SOUTH);
        applyFilter();
    }

    DataTable<T> widths(int... sizes) {
        for (int i = 0; i < sizes.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(sizes[i]);
        }
        return this;
    }

    // Cột hiển thị chuỗi tiếng Việt, cần so sánh theo giá trị gốc.
    void numeric(int col) {
        sorter.setComparator(col, java.util.Comparator.comparingLong(v ->
                Long.parseLong(v.toString().replaceAll("[^0-9]", ""))));
    }

    void chronological(int col) {
        sorter.setComparator(col, java.util.Comparator.comparing(v -> {
            String text = v.toString();
            if (text.equals("—")) return "";
            String d = text.substring(text.length() - 10);
            String hour = text.length() > 10 ? text.substring(0, 5) : "";
            return d.substring(6) + d.substring(3, 5) + d.substring(0, 2) + hour;
        }));
    }

    void action(JButton button) { actions.add(button); }
    void total(ToLongFunction<T> price) { this.price = price; applyFilter(); }

    T selected() {
        int row = table.getSelectedRow();
        if (row < 0) throw new GymException("Hãy chọn một dòng trong bảng.");
        // Vị trí hiển thị có thể thay đổi sau khi lọc và sắp xếp.
        return items.get(table.convertRowIndexToModel(row));
    }

    private String simplify(String s) {
        return Normalizer.normalize(s.toLowerCase(java.util.Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    private void applyFilter() {
        String key = simplify(query.getText().strip());
        sorter.setRowFilter(new RowFilter<>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> row) {
                boolean found = key.isEmpty(), allowed = filter.getSelectedIndex() <= 0;
                for (int i = 0; i < row.getValueCount(); i++) {
                    String value = row.getStringValue(i);
                    if (value.equals(filter.getSelectedItem())) allowed = true;
                    if (simplify(value).contains(key)) found = true;
                }
                return found && allowed;
            }
        });
        String text = table.getRowCount() + " kết quả";
        if (price != null) {
            long sum = 0;
            for (int i=0; i<table.getRowCount(); i++)
                sum += price.applyAsLong(items.get(table.convertRowIndexToModel(i)));
            text += "     •     " + money(sum);
        }
        count.setText(text);
    }
}

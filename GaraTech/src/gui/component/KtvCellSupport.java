package gui.component;

import dao.NhanVienDao.KtvWithLoad;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/**
 * Helper dùng chung cho ô chọn KTV trực tiếp trong JTable (inline ComboBox + renderer).
 */
public final class KtvCellSupport {

    private KtvCellSupport() {}

    public record KtvOption(KtvWithLoad ktv) {
        public String maNV() {
            return ktv == null ? null : ktv.nhanVien().getMaNV();
        }

        public String hoTen() {
            return ktv == null ? "Chưa phân công" : ktv.nhanVien().getHoTen();
        }

        @Override
        public String toString() {
            return ktv == null ? "-- Chưa phân công --" : ktv.formatComboText();
        }
    }

    public static TableCellRenderer createRenderer(BiPredicate<JTable, Integer> rowEditable) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                boolean editable = rowEditable != null && rowEditable.test(table, row);
                boolean assigned = false;
                String text = "Chưa phân công";
                if (value instanceof KtvOption opt) {
                    assigned = opt.ktv() != null;
                    text = opt.hoTen();
                } else if (value != null && !value.toString().isBlank()) {
                    text = value.toString();
                    assigned = !"Chưa phân công".equalsIgnoreCase(text);
                }

                lbl.setText(editable ? text + "  ▾" : text);
                lbl.setFont(Theme.font(assigned ? Font.BOLD : Font.ITALIC, 12));
                if (!isSelected) {
                    lbl.setBackground(editable
                            ? (assigned ? new Color(0xEFF6FF) : new Color(0xFFFBEB))
                            : Color.WHITE);
                }
                lbl.setForeground(assigned ? new Color(0x1E3A8A) : new Color(0xB45309));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };
    }

    public static TableCellEditor createEditor(Supplier<List<KtvWithLoad>> ktvSupplier) {
        return new DefaultCellEditor(new JComboBox<KtvOption>()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                         boolean isSelected, int row, int column) {
                @SuppressWarnings("unchecked")
                JComboBox<KtvOption> cb = (JComboBox<KtvOption>) getComponent();
                cb.setFont(Theme.font(Font.PLAIN, 12));
                cb.removeAllItems();
                KtvOption emptyOpt = new KtvOption(null);
                cb.addItem(emptyOpt);

                String currentMaNV = (value instanceof KtvOption opt) ? opt.maNV() : null;
                KtvOption selectedOpt = emptyOpt;
                List<KtvWithLoad> list = ktvSupplier.get();
                if (list != null) {
                    for (KtvWithLoad k : list) {
                        KtvOption opt = new KtvOption(k);
                        cb.addItem(opt);
                        if (currentMaNV != null && currentMaNV.equals(k.nhanVien().getMaNV())) {
                            selectedOpt = opt;
                        }
                    }
                }
                cb.setSelectedItem(selectedOpt);
                return cb;
            }
        };
    }
}

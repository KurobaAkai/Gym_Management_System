package gym.view;

import javax.swing.*;
import java.awt.*;
import static gym.view.Ui.*;

// Bộ biểu tượng nét vẽ đơn giản, không cần tải ảnh hoặc font ngoài.
class Symbol implements Icon {
    private final int type;
    private final Color color;
    Symbol(int type, Color color) { this.type = type; this.color = color; }
    public int getIconWidth() { return 22; }
    public int getIconHeight() { return 22; }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D b = smooth(g);
        b.translate(x, y);
        b.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        b.setColor(color);
        switch (type) {
            case 0 -> {
                for (int i : new int[]{2, 13})
                    for (int j : new int[]{2, 13}) b.drawRoundRect(i, j, 7, 7, 2, 2);
            }
            case 1 -> {
                b.drawOval(4, 3, 7, 7);
                b.drawArc(1, 13, 13, 12, 0, 180);
                b.drawArc(10, 3, 7, 7, -70, 140);
                b.drawArc(9, 13, 11, 12, 0, 78);
            }
            case 2 -> {
                b.rotate(-0.65, 11, 11);
                b.setStroke(new BasicStroke(3.2f, 1, 1));
                b.drawLine(2, 11, 20, 11);
                for (int i : new int[]{5, 17}) b.drawLine(i, 5, i, 17);
                for (int i : new int[]{1, 21}) b.drawLine(i, 8, i, 14);
            }
            case 3 -> {
                b.drawRoundRect(1, 4, 20, 14, 4, 4);
                b.drawLine(1, 9, 21, 9);
                b.drawLine(5, 14, 9, 14);
            }
            case 4 -> {
                b.drawOval(2, 2, 18, 18);
                b.drawPolyline(new int[]{6,10,16}, new int[]{11,15,8}, 3);
            }
            case 5 -> {
                b.drawRoundRect(4, 1, 14, 20, 3, 3);
                for (int i : new int[]{6,10,15}) b.drawLine(8, i, i == 15 ? 11 : 14, i);
            }
            case 6 -> { b.drawOval(5,5,12,12); for (int i=0;i<8;i++) { b.drawLine(11,1,11,2); b.rotate(Math.PI/4,11,11); } }
            case 7 -> {
                b.drawPolyline(new int[]{9,3,3,9}, new int[]{3,3,19,19},4);
                b.drawLine(9,11,20,11);
                b.drawPolyline(new int[]{16,20,16},new int[]{7,11,15},3);
            }
        }
        b.dispose();
    }
}

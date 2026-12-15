package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

// Health bar with the numbers drawn on top.
public class HpBar extends JComponent {
    private int value = 1;
    private int max = 1;
    private String prefix = "HP";

    public HpBar() {
        setPreferredSize(new Dimension(220, 24));
        setMinimumSize(new Dimension(100, 24));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
    }

    public void setValues(int value, int max) {
        this.value = Math.max(0, value);
        this.max = Math.max(1, max);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        double ratio = Math.min(1.0, (double) value / max);
        Color bar;
        String text = prefix + " " + value + " / " + max;
        FontMetrics metrics;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (ratio > 0.6) {
            bar = new Color(0x3f, 0x9a, 0x52);
        } else if (ratio > 0.3) {
            bar = new Color(0xc8, 0x9a, 0x2c);
        } else {
            bar = new Color(0xb8, 0x2c, 0x34);
        }
        g2.setColor(new Color(0x10, 0x0c, 0x0a));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(bar);
        g2.fillRoundRect(1, 1, (int) ((getWidth() - 3) * ratio), getHeight() - 3, 9, 9);
        g2.setColor(Theme.GOLD_DARK);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        metrics = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        g2.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        g2.dispose();
    }
}

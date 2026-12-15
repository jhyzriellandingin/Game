package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

// Flat rounded button in the dark red and gold style.
public class ThemedButton extends JButton {
    private boolean hover = false;
    private final boolean accent;

    public ThemedButton(String text, boolean accent) {
        super(text);
        this.accent = accent;
        setFont(Theme.BODY_BOLD);
        setForeground(Theme.TEXT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setMargin(new java.awt.Insets(8, 18, 8, 18));
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();

        return new Dimension(Math.max(size.width, 90), Math.max(size.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Color fill;
        Color edge;
        FontMetrics metrics;
        String text = getText();
        int x;
        int y;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (!isEnabled()) {
            fill = new Color(0x24, 0x1f, 0x1c);
            edge = new Color(0x4a, 0x41, 0x38);
        } else if (getModel().isPressed()) {
            fill = Theme.RED_DARK;
            edge = Theme.GOLD;
        } else if (hover) {
            fill = accent ? Theme.RED : new Color(0x45, 0x2c, 0x2c);
            edge = Theme.GOLD;
        } else {
            fill = accent ? Theme.RED_DARK : Theme.PANEL_LIGHT;
            edge = Theme.GOLD_DARK;
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(edge);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setFont(getFont());
        metrics = g2.getFontMetrics();
        x = (getWidth() - metrics.stringWidth(text)) / 2;
        y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.setColor(isEnabled() ? (hover ? Theme.GOLD : Theme.TEXT) : new Color(0x70, 0x66, 0x5a));
        g2.drawString(text, x, y);
        g2.dispose();
    }
}

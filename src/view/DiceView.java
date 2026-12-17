package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * A d20 that tumbles for a moment and then lands on the real roll.
 * A natural 20 glows gold and a natural 1 glows red.
 */
public class DiceView extends JComponent {
    private int value = 20;
    private double angle = 0;
    private Timer timer;
    private int frame = 0;

    public DiceView() {
        setPreferredSize(new Dimension(110, 110));
    }

    public void setValue(int value) {
        this.value = value;
        this.angle = 0;
        repaint();
    }

    public void roll(int finalValue, Runnable done) {
        if (timer != null) {
            timer.stop();
        }
        frame = 0;
        timer = new Timer(45, null);
        timer.addActionListener(e -> {
            frame++;
            angle += 0.55;
            if (frame >= 14) {
                timer.stop();
                value = finalValue;
                angle = 0;
                repaint();
                if (done != null) {
                    done.run();
                }
            } else {
                value = 1 + (int) (Math.random() * 20);
                repaint();
            }
        });
        timer.start();
    }

    public void stopNow(int finalValue) {
        if (timer != null) {
            timer.stop();
        }
        setValue(finalValue);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int radius = Math.min(getWidth(), getHeight()) / 2 - 8;
        Polygon hex = new Polygon();
        Color edge = Theme.GOLD;
        Color glow = null;
        FontMetrics metrics;
        String text = String.valueOf(value);
        boolean rolling = timer != null && timer.isRunning();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (!rolling && value == 20) {
            glow = new Color(0xff, 0xd0, 0x50, 90);
        } else if (!rolling && value == 1) {
            glow = new Color(0xe0, 0x30, 0x30, 100);
            edge = Theme.BAD;
        }
        if (glow != null) {
            g2.setColor(glow);
            g2.fillOval(cx - radius - 6, cy - radius - 6, (radius + 6) * 2, (radius + 6) * 2);
        }
        for (int i = 0; i < 6; i++) {
            hex.addPoint((int) (cx + radius * Math.cos(Math.PI / 3 * i + Math.PI / 6)),
                         (int) (cy + radius * Math.sin(Math.PI / 3 * i + Math.PI / 6)));
        }
        AffineTransform saved = g2.getTransform();
        g2.rotate(angle, cx, cy);
        g2.setPaint(new GradientPaint(cx, cy - radius, new Color(0x5a, 0x1e, 0x24), cx, cy + radius, new Color(0x24, 0x0c, 0x10)));
        g2.fillPolygon(hex);
        g2.setColor(edge);
        g2.setStroke(new java.awt.BasicStroke(2.5f));
        g2.drawPolygon(hex);
        g2.setStroke(new java.awt.BasicStroke(1f));
        for (int i = 0; i < 6; i += 2) {
            g2.drawLine(cx, cy, hex.xpoints[i], hex.ypoints[i]);
        }
        g2.setTransform(saved);
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 34));
        metrics = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        g2.drawString(text, cx - metrics.stringWidth(text) / 2, cy + metrics.getAscent() / 2 - 3);
        g2.dispose();
    }
}

package view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

// Framed square picture.
public class PortraitPanel extends JComponent {
    private BufferedImage image;
    private final int size;

    public PortraitPanel(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (image != null) {
            g2.setClip(new java.awt.geom.RoundRectangle2D.Double(3, 3, size - 6, size - 6, 14, 14));
            g2.drawImage(image, 3, 3, size - 6, size - 6, null);
            g2.setClip(null);
        }
        g2.setColor(Theme.GOLD_DARK);
        g2.setStroke(new java.awt.BasicStroke(3f));
        g2.drawRoundRect(2, 2, size - 5, size - 5, 16, 16);
        g2.dispose();
    }
}

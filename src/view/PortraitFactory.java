package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import util.FileHelper;

/**
 * Gives every hero and enemy a portrait. A PNG named after the entity id in src/images
 * (for example goblin.png or warrior.png) is used when it exists. Otherwise a simple
 * placeholder is painted so the game always has a picture.
 */
public class PortraitFactory {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final int SIZE = 240;

    public static BufferedImage get(String id, String kind, boolean boss) {
        String key = id + "|" + kind + "|" + boss;
        BufferedImage image = CACHE.get(key);
        File file;

        if (image != null) {
            return image;
        }
        file = FileHelper.imageFile(id + ".png");
        if (file.exists()) {
            try {
                image = scale(ImageIO.read(file));
            } catch (Exception e) {
                image = null;
            }
        }
        if (image == null) {
            image = paint(id, kind, boss);
        }
        CACHE.put(key, image);
        return image;
    }

    private static BufferedImage scale(BufferedImage source) {
        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, SIZE, SIZE, null);
        g.dispose();
        return out;
    }

    private static Color tint(String kind) {
        switch (kind) {
            case "Warrior": return new Color(0xa8, 0x30, 0x30);
            case "Rogue": return new Color(0x2f, 0x8a, 0x84);
            case "Mage": return new Color(0x6a, 0x4a, 0xb8);
            case "Humanoid": return new Color(0x58, 0x86, 0x3c);
            case "Dark": return new Color(0x6a, 0x34, 0x9a);
            case "Beast": return new Color(0x9a, 0x6a, 0x34);
            case "Aquatic": return new Color(0x2c, 0x6e, 0xa8);
            default: return new Color(0x70, 0x60, 0x50);
        }
    }

    private static BufferedImage paint(String id, String kind, boolean boss) {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Color color = tint(kind);
        Color dark = color.darker().darker().darker();
        int c = SIZE / 2;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new RadialGradientPaint(c, c - 20, SIZE * 0.75f, new float[]{0f, 1f}, new Color[]{color.darker(), new Color(0x0c, 0x08, 0x08)}));
        g.fillRect(0, 0, SIZE, SIZE);
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new Ellipse2D.Double(c - 70, SIZE - 40, 140, 22));
        switch (kind) {
            case "Warrior": drawWarrior(g, c, color); break;
            case "Rogue": drawRogue(g, c, color); break;
            case "Mage": drawMage(g, c, color); break;
            case "Humanoid": drawHumanoid(g, c, color, dark, id.contains("hob") || boss); break;
            case "Dark": drawSkull(g, c, color, id.contains("grimlin")); break;
            case "Beast": drawBeast(g, c, color); break;
            case "Aquatic": drawFish(g, c, color); break;
            default: drawHumanoid(g, c, color, dark, false);
        }
        if (boss) {
            drawCrown(g, c);
        }
        g.dispose();
        return image;
    }

    private static void drawHumanoid(Graphics2D g, int c, Color color, Color dark, boolean big) {
        int head = big ? 96 : 84;

        g.setColor(dark);
        g.fillRoundRect(c - 60, c + 20, 120, 120, 40, 40);
        g.setColor(color);
        g.fillPolygon(new Polygon(new int[]{c - head / 2 - 26, c - head / 2 + 6, c - head / 2 + 4}, new int[]{c - 20, c - 54, c - 4}, 3));
        g.fillPolygon(new Polygon(new int[]{c + head / 2 + 26, c + head / 2 - 6, c + head / 2 - 4}, new int[]{c - 20, c - 54, c - 4}, 3));
        g.fill(new Ellipse2D.Double(c - head / 2.0, c - 60, head, head + 6));
        g.setColor(new Color(0xff, 0xe0, 0x50));
        g.fill(new Ellipse2D.Double(c - 26, c - 28, 16, 12));
        g.fill(new Ellipse2D.Double(c + 10, c - 28, 16, 12));
        g.setColor(Color.BLACK);
        g.fillOval(c - 20, c - 26, 5, 8);
        g.fillOval(c + 16, c - 26, 5, 8);
        g.setColor(Color.WHITE);
        g.fillPolygon(new Polygon(new int[]{c - 16, c - 8, c - 12}, new int[]{c + 4, c + 4, c + 16}, 3));
        g.fillPolygon(new Polygon(new int[]{c + 8, c + 16, c + 12}, new int[]{c + 4, c + 4, c + 16}, 3));
    }

    private static void drawSkull(Graphics2D g, int c, Color color, boolean hooded) {
        if (hooded) {
            g.setColor(color.darker().darker());
            g.fillRoundRect(c - 82, c - 70, 164, 190, 90, 90);
        }
        g.setColor(new Color(0xe6, 0xdd, 0xc8));
        g.fill(new Ellipse2D.Double(c - 56, c - 70, 112, 104));
        g.fillRoundRect(c - 34, c + 18, 68, 46, 14, 14);
        g.setColor(new Color(0x14, 0x08, 0x1c));
        g.fill(new Ellipse2D.Double(c - 40, c - 32, 32, 36));
        g.fill(new Ellipse2D.Double(c + 8, c - 32, 32, 36));
        g.fillPolygon(new Polygon(new int[]{c - 6, c + 6, c}, new int[]{c + 6, c + 6, c - 8}, 3));
        g.setColor(new Color(0xb0, 0x60, 0xff));
        g.fillOval(c - 30, c - 20, 12, 12);
        g.fillOval(c + 18, c - 20, 12, 12);
        g.setColor(new Color(0x14, 0x08, 0x1c));
        for (int i = -24; i <= 24; i += 12) {
            g.fillRect(c + i - 1, c + 24, 3, 36);
        }
    }

    private static void drawBeast(Graphics2D g, int c, Color color) {
        g.setColor(color.darker());
        g.fillPolygon(new Polygon(new int[]{c - 76, c - 28, c - 62}, new int[]{c - 56, c - 34, c + 14}, 3));
        g.fillPolygon(new Polygon(new int[]{c + 76, c + 28, c + 62}, new int[]{c - 56, c - 34, c + 14}, 3));
        g.setColor(color);
        g.fill(new Ellipse2D.Double(c - 70, c - 50, 140, 120));
        g.setColor(color.brighter());
        g.fill(new Ellipse2D.Double(c - 34, c + 0, 68, 62));
        g.setColor(Color.BLACK);
        g.fillOval(c - 12, c + 12, 24, 16);
        g.setColor(new Color(0xff, 0xc0, 0x30));
        g.fillPolygon(new Polygon(new int[]{c - 50, c - 18, c - 44}, new int[]{c - 18, c - 8, c + 2}, 3));
        g.fillPolygon(new Polygon(new int[]{c + 50, c + 18, c + 44}, new int[]{c - 18, c - 8, c + 2}, 3));
        g.setColor(Color.WHITE);
        g.fillPolygon(new Polygon(new int[]{c - 22, c - 12, c - 18}, new int[]{c + 42, c + 42, c + 62}, 3));
        g.fillPolygon(new Polygon(new int[]{c + 12, c + 22, c + 18}, new int[]{c + 42, c + 42, c + 62}, 3));
    }

    private static void drawFish(Graphics2D g, int c, Color color) {
        g.setColor(color.darker());
        g.fillPolygon(new Polygon(new int[]{c + 52, c + 110, c + 110}, new int[]{c, c - 54, c + 54}, 3));
        g.fillPolygon(new Polygon(new int[]{c - 20, c + 10, c + 30}, new int[]{c - 46, c - 90, c - 40}, 3));
        g.setColor(color);
        g.fill(new Ellipse2D.Double(c - 90, c - 54, 190, 108));
        g.setColor(color.brighter());
        g.fill(new Ellipse2D.Double(c - 72, c + 4, 130, 40));
        g.setColor(Color.WHITE);
        g.fillOval(c - 66, c - 22, 26, 26);
        g.setColor(Color.BLACK);
        g.fillOval(c - 58, c - 14, 12, 12);
        g.setColor(new Color(0x0c, 0x20, 0x30));
        g.setStroke(new BasicStroke(3));
        g.drawArc(c - 90, c + 6, 36, 20, 200, 120);
        g.setStroke(new BasicStroke(1));
    }

    private static void drawWarrior(Graphics2D g, int c, Color color) {
        g.setColor(color.darker().darker());
        g.fillRoundRect(c - 62, c + 24, 124, 120, 40, 40);
        g.setColor(new Color(0xc8, 0xc8, 0xd0));
        g.fill(new Ellipse2D.Double(c - 46, c - 62, 92, 100));
        g.setColor(new Color(0x88, 0x88, 0x98));
        g.fillRect(c - 46, c - 6, 92, 14);
        g.setColor(new Color(0x14, 0x10, 0x10));
        g.fillRect(c - 6, c - 6, 12, 44);
        g.setColor(color);
        g.fillPolygon(new Polygon(new int[]{c - 8, c + 8, c + 40, c + 14}, new int[]{c - 62, c - 62, c - 100, c - 40}, 4));
    }

    private static void drawRogue(Graphics2D g, int c, Color color) {
        g.setColor(color.darker().darker());
        g.fillPolygon(new Polygon(new int[]{c - 80, c, c + 80, c + 60, c - 60}, new int[]{c + 130, c - 90, c + 130, c + 134, c + 134}, 5));
        g.setColor(new Color(0x0c, 0x10, 0x10));
        g.fill(new Ellipse2D.Double(c - 36, c - 44, 72, 82));
        g.setColor(new Color(0xf0, 0xe0, 0x80));
        g.fillOval(c - 24, c - 12, 16, 8);
        g.fillOval(c + 8, c - 12, 16, 8);
        g.setColor(color.brighter());
        g.setStroke(new BasicStroke(5));
        g.drawLine(c + 40, c + 110, c + 76, c + 40);
        g.setStroke(new BasicStroke(1));
    }

    private static void drawMage(Graphics2D g, int c, Color color) {
        g.setColor(color.darker().darker());
        g.fillRoundRect(c - 62, c + 26, 124, 120, 40, 40);
        g.setColor(new Color(0xe8, 0xc8, 0xa8));
        g.fill(new Ellipse2D.Double(c - 36, c - 30, 72, 76));
        g.setColor(color);
        g.fillPolygon(new Polygon(new int[]{c - 74, c + 74, c + 6}, new int[]{c - 24, c - 24, c - 120}, 3));
        g.setColor(new Color(0xff, 0xd8, 0x60));
        g.fillOval(c - 8, c - 80, 16, 16);
        g.setColor(new Color(0xd8, 0xd8, 0xd8));
        g.fill(new Ellipse2D.Double(c - 36, c + 14, 72, 70));
        g.setColor(Color.BLACK);
        g.fillOval(c - 18, c - 8, 7, 9);
        g.fillOval(c + 11, c - 8, 7, 9);
    }

    private static void drawCrown(Graphics2D g, int c) {
        g.setPaint(new GradientPaint(c, 8, new Color(0xff, 0xe0, 0x70), c, 50, new Color(0xc0, 0x88, 0x20)));
        g.fillPolygon(new Polygon(new int[]{c - 52, c - 52, c - 28, c - 8, c + 8, c + 28, c + 52, c + 52},
                                  new int[]{54, 22, 40, 14, 40, 14, 22, 54}, 8));
        g.setColor(new Color(0xa0, 0x20, 0x20));
        g.fillOval(c - 6, 32, 12, 12);
    }
}

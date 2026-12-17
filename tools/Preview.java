package io.github.msiciliag.cruzdominica;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Generate the settings thumbnail from the same raw intensities as the toy. */
public final class Preview {
    // Widths of the rows in Nothing's Phone (3) LED allocation diagram, top to middle.
    private static final int[] WIDTHS = {7, 11, 15, 17, 19, 21, 21, 23, 23, 25, 25, 25, 25};

    public static void main(String[] args) throws Exception {
        int[] frame = DominicanCross.frame();
        ImageIO.write(render(frame, false), "png", new File(args[0], "cross.png"));
        ImageIO.write(render(frame, true), "png", new File(args[0], "mark.png"));
    }

    private static BufferedImage render(int[] frame, boolean icon) {
        BufferedImage image = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!icon) {
            g.setColor(Color.BLACK);
            g.fillOval(0, 0, 512, 512);
        }
        double led = 13.05;
        double pitch = (440 - led) / 24;
        for (int y = 0; y < 25; y++) {
            int width = WIDTHS[Math.min(y, 24 - y)];
            for (int x = 0; x < 25; x++) {
                int value = frame[25 * y + x];
                if (Math.abs(x - 12) > width / 2) {
                    if (value != 0) throw new IllegalStateException("LED outside circle");
                    continue;
                }
                if (icon && value == 0) continue;
                // Approximate perceived brightness on a phone screen.
                int level = value == 0 ? 28 : (int) Math.round(255 * Math.pow(value / 2047.0, 1 / 2.2));
                g.setColor(icon ? new Color(255, 255, 255, level) : new Color(level, level, level));
                g.fill(new Rectangle2D.Double(36 + x * pitch, 36 + y * pitch, led, led));
            }
        }
        g.dispose();
        return image;
    }
}
